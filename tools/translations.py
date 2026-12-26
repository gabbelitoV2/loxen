import hashlib
import json
import os
from pathlib import Path

DIRECTORY = Path(__file__).resolve().parent.parent / ".translations"
MAX_USES = 5


def key_of(model, source, old_source=None, kotlin_before=None):
    digest = hashlib.sha256()
    for part in (model, source, old_source, kotlin_before):
        data = b"none" if part is None else b"text" + part.encode("utf-8")
        digest.update(len(data).to_bytes(8, "big"))
        digest.update(data)
    return digest.hexdigest()


# Every translation is written here as soon as the model has answered, so a run that is stopped, or whose files are held
# back because they do not build, does not pay for them again. A file that still fails after MAX_USES runs is translated
# anew.
class Translations:
    def __init__(self, directory=DIRECTORY):
        self.directory = Path(directory)

    def file(self, path):
        return self.directory / (hashlib.sha256(path.encode("utf-8")).hexdigest()[:32] + ".json")

    def read(self, path):
        try:
            saved = json.loads(self.file(path).read_text(encoding="utf-8"))
        except (OSError, ValueError):
            return None
        return saved if isinstance(saved, dict) and saved.get("path") == path else None

    def write(self, saved):
        target = self.file(saved["path"])
        temporary = target.with_suffix(".tmp")
        try:
            self.directory.mkdir(parents=True, exist_ok=True)
            temporary.write_text(json.dumps(saved, ensure_ascii=False), encoding="utf-8", newline="\n")
            os.replace(temporary, target)
        except OSError as error:
            print(f"could not save the translation of {saved['path']}: {error}")

    def find(self, path, key):
        saved = self.read(path)
        if saved is None or saved.get("key") != key or saved.get("uses", 0) >= MAX_USES:
            return None
        return saved

    def keep(self, path, key, kotlin, meta, tokens_in, tokens_out, warning, ported_at, uses=0):
        self.write({
            "path": path, "key": key, "ported_at": ported_at, "uses": uses, "tokens_in": tokens_in,
            "tokens_out": tokens_out, "warning": warning, "meta": meta, "kotlin": kotlin,
        })

    def improve(self, path, ported_at, kotlin):
        saved = self.read(path)
        if saved is None or ported_at is None or saved.get("ported_at") != ported_at:
            return False
        saved["kotlin"] = kotlin
        self.write(saved)
        return True
