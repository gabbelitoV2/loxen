import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

TOOLS = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(TOOLS))
import fix
import port
import translations

ENTRY = {
    "path": "Moblin/Various/Thing.swift", "tier": "logic", "kotlin_path": "app/src/main/java/com/moblin/android/Thing.kt",
    "kotlin_package": "com.moblin.android", "sha256": "new", "deps": [], "wave": 0, "lines": 1,
}


class FakeBackend:
    name = "api"
    model = "fake"

    def __init__(self):
        self.calls = 0

    def complete(self, system, user):
        self.calls += 1
        meta = json.dumps({"notes": [], "unsupported": ["gap"]})
        kotlin = f"package com.moblin.android\n\nval answer = {self.calls}\n"
        return f"```json\n{meta}\n```\n```kotlin\n{kotlin}```\n", 100, 10


class TranslationsSuite(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name) / "moblin"
        self.out = Path(temporary.name) / "loxen"
        self.swift = self.root / ENTRY["path"]
        self.swift.parent.mkdir(parents=True)
        self.kotlin = self.out / ENTRY["kotlin_path"]
        self.store = translations.Translations(self.out / ".translations")
        self.backend = FakeBackend()
        self.write_swift("let answer = 1\n")

    def write_swift(self, text):
        self.swift.write_text(text, encoding="utf-8", newline="\n")

    def port(self, **options):
        system, tiers = port.load_prompts()
        return port.port_one(self.backend, ENTRY, self.root, self.out, {ENTRY["path"]: ENTRY}, system, tiers,
                             store=self.store, **options)

    def test_a_lost_translation_is_not_paid_for_again(self):
        first = self.port()
        translated = self.kotlin.read_text(encoding="utf-8")
        self.kotlin.unlink()
        second = self.port()
        self.assertEqual(1, self.backend.calls)
        self.assertEqual(translated, self.kotlin.read_text(encoding="utf-8"))
        self.assertNotIn("reused", first)
        self.assertTrue(second["reused"])
        self.assertEqual(["gap"], second["unsupported"])

    def test_a_changed_swift_file_is_translated(self):
        self.port()
        self.write_swift("let answer = 2\n")
        self.assertNotIn("reused", self.port())
        self.assertEqual(2, self.backend.calls)

    def test_fresh_asks_the_model_again_and_saves_the_answer(self):
        self.port()
        self.port(fresh=True)
        self.assertEqual(2, self.backend.calls)
        self.port()
        self.assertEqual(2, self.backend.calls)
        self.assertIn("answer = 2", self.kotlin.read_text(encoding="utf-8"))

    def test_a_file_that_keeps_failing_is_translated_anew(self):
        for _ in range(translations.MAX_USES + 1):
            self.port()
        self.assertEqual(1, self.backend.calls)
        self.port()
        self.assertEqual(2, self.backend.calls)

    def test_fixed_compile_errors_are_saved_too(self):
        ported = self.port()
        fixed = "package com.moblin.android\n\nval answer = 42\n"
        self.assertTrue(self.store.improve(ENTRY["path"], ported["ported_at"], fixed))
        self.kotlin.unlink()
        self.port()
        self.assertEqual(fixed, self.kotlin.read_text(encoding="utf-8"))

    def test_the_fixer_saves_what_it_fixes_before_the_next_file(self):
        ported = self.port()
        fixed = "package com.moblin.android\n\nval answer = 43\n"

        def fix_one(backend, path, *_):
            path.write_text(fixed, encoding="utf-8", newline="\n")
            return 0.1, 1, 1

        class Stopped(BaseException):
            pass

        compiles = mock.Mock(side_effect=["errors", Stopped()])
        inventory = {"root": str(self.root), "files": [ENTRY]}
        with mock.patch.multiple(
            fix, ROOT=self.out, load_inventory=lambda: (inventory, {self.kotlin: ENTRY}, {ENTRY["path"]: ENTRY}),
            find_java_home=lambda: "java", compile_kotlin=compiles, parse_errors=lambda _: {self.kotlin: ["error"]},
            symbol_index=dict, fix_imports=lambda *_: 0, is_hand_written=lambda *_: False, fix_one=fix_one,
        ), mock.patch.object(fix.postprocess, "run"), mock.patch.object(port, "pick_backend", lambda _: self.backend), \
                mock.patch.object(port, "load_json", lambda *_: {ENTRY["path"]: ported}), \
                mock.patch.object(translations, "Translations", lambda: self.store), \
                mock.patch.object(sys, "argv", ["fix.py"]), mock.patch("builtins.print"):
            with self.assertRaises(Stopped):
                fix.main()
        self.kotlin.unlink()
        self.assertTrue(self.port()["reused"])
        self.assertEqual(fixed, self.kotlin.read_text(encoding="utf-8"))

    def test_a_fix_in_a_file_from_another_run_changes_nothing(self):
        self.port()
        self.assertFalse(self.store.improve(ENTRY["path"], "2026-01-01T00:00:00+00:00", "package other\n"))
        self.assertFalse(self.store.improve(ENTRY["path"], None, "package other\n"))
        self.assertFalse(self.store.improve("Moblin/Other.swift", "2026-01-01T00:00:00+00:00", "package other\n"))
        self.port()
        self.assertIn("answer = 1", self.kotlin.read_text(encoding="utf-8"))

    def test_a_damaged_file_is_ignored(self):
        self.port()
        self.store.file(ENTRY["path"]).write_text('{"path": "Moblin/Var', encoding="utf-8")
        self.port()
        self.assertEqual(2, self.backend.calls)

    def test_a_diff_counts_only_from_the_same_kotlin_and_swift(self):
        git = ["git", "-C", str(self.root), "-c", "user.name=t", "-c", "user.email=t@example.com"]
        for command in (["init", "-q"], ["add", "-A"], ["commit", "-q", "-m", "old"]):
            subprocess.run([*git, *command], check=True, capture_output=True)
        previous = {"status": "error", "previous_commit": port.git_head(self.root)}
        self.write_swift("let answer = 2\n")
        before = "package com.moblin.android\n\nval answer = 0\n"
        self.kotlin.parent.mkdir(parents=True)

        def run(kotlin):
            self.kotlin.write_text(kotlin, encoding="utf-8", newline="\n")
            return self.port(previous=previous, incremental=True)

        self.assertEqual("incremental", run(before)["mode"])
        self.assertTrue(run(before)["reused"])
        self.assertEqual(1, self.backend.calls)
        self.assertNotIn("reused", run(before + "val hook = 1\n"))
        self.assertEqual(2, self.backend.calls)


if __name__ == "__main__":
    unittest.main()
