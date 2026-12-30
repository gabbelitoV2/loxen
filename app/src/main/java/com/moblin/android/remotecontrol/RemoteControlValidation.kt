package com.moblin.android.remotecontrol

import com.moblin.android.various.utils.Identifiable
import com.moblin.android.various.utils.Named
import java.util.UUID

fun <T> isValidChange(old: T, new: T, disabled: Boolean = false, isValid: (T) -> Boolean = { true }): Boolean {
    return old == new || !disabled && isValid(new)
}

fun isValidReference(old: UUID?, new: UUID?, ids: Set<UUID>): Boolean {
    return isValidChange(old, new) { value ->
        value?.let { ids.contains(it) } ?: true
    }
}

fun <T> isValidRemoteControlName(item: T, items: List<T>, oldItems: List<T>): Boolean
    where T : Named, T : Identifiable<UUID>
{
    if (oldItems.firstOrNull { it.id == item.id }?.name == item.name) {
        return true
    }
    return item.name.isNotEmpty() && !items.any { it.id != item.id && it.name == item.name }
}

fun hasUniqueRemoteControlIds(items: List<Identifiable<*>>): Boolean {
    return items.map { it.id }.toSet().size == items.size
}
