package com.moblin.android.view.utils

import androidx.compose.runtime.Composable
import com.moblin.android.localized
import com.moblin.android.various.utils.Named
import com.moblin.android.various.utils.makeUniqueName
import com.moblin.android.LocalOnNavigate
import com.moblin.android.platform.swiftui.NavigationLink

fun nameInUseError(name: String, existingNames: List<String>): String? {
    if (existingNames.contains(name)) {
        return localized("The name '$name' is already in use.")
    }
    return null
}

private fun onChange(value: String, name: String, existingNames: List<Named>): String? {
    if (value.isEmpty()) {
        return localized("Empty names are not allowed.")
    } else if (value == name) {
        return null
    } else {
        return nameInUseError(value, existingNames.map { it.name })
    }
}

@Composable
fun NameEditView(
    name: String,
    onNameChange: (String) -> Unit,
    onNavigate: (String) -> Unit = LocalOnNavigate.current,
    existingNames: List<Named> = emptyList(),
) {
    NavigationLink(
        destination = {
            TextEditView(
                title = localized("Name"),
                value = name,
                capitalize = true,
                onChange = { onChange(it, name, existingNames) },
                onSubmit = { onNameChange(it) },
            )
        },
    ) {
        TextItemLocalizedView(name = "Name", value = name)
    }
}

fun makeCreateName(name: String, baseName: String, existingNames: List<Named>): String {
    val name = name.trim()
    if (name.isEmpty()) {
        return makeUniqueName(name = baseName, existingNames = existingNames)
    }
    return name
}
