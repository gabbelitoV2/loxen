package com.moblin.android.remotecontrol

import com.moblin.android.platform.codable.codableJson
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.serializer

@Serializable(with = RemoteControlJsonValue.Serializer::class)
sealed class RemoteControlJsonValue {
    data object Null : RemoteControlJsonValue()

    data class Bool(val value: Boolean) : RemoteControlJsonValue()

    data class Number(val value: Double) : RemoteControlJsonValue()

    data class String(val value: kotlin.String) : RemoteControlJsonValue()

    data class Array(val value: List<RemoteControlJsonValue>) : RemoteControlJsonValue()

    data class Object(val value: Map<kotlin.String, RemoteControlJsonValue>) : RemoteControlJsonValue()

    object Serializer : KSerializer<RemoteControlJsonValue> {
        override val descriptor: SerialDescriptor = JsonElement.serializer().descriptor

        override fun serialize(encoder: Encoder, value: RemoteControlJsonValue) {
            (encoder as JsonEncoder).encodeJsonElement(remoteControlJsonValueToJsonElement(value))
        }

        override fun deserialize(decoder: Decoder): RemoteControlJsonValue {
            return remoteControlJsonValueFromJsonElement((decoder as JsonDecoder).decodeJsonElement())
        }
    }
}

fun remoteControlMergePatch(
    value: RemoteControlJsonValue,
    patch: RemoteControlJsonValue,
): RemoteControlJsonValue? {
    return when {
        value is RemoteControlJsonValue.Object && patch is RemoteControlJsonValue.Object ->
            if (isEnumCase(value.value) && isEnumCase(patch.value)) patch else mergeObject(value.value, patch.value)
        value is RemoteControlJsonValue.Array && patch is RemoteControlJsonValue.Array ->
            mergeArray(value.value, patch.value)
        value is RemoteControlJsonValue.Null ||
            patch is RemoteControlJsonValue.Null ||
            (value is RemoteControlJsonValue.Bool && patch is RemoteControlJsonValue.Bool) ||
            (value is RemoteControlJsonValue.Number && patch is RemoteControlJsonValue.Number) ||
            (value is RemoteControlJsonValue.String && patch is RemoteControlJsonValue.String) ->
            patch
        else -> null
    }
}

private fun isEnumCase(members: Map<String, RemoteControlJsonValue>): Boolean {
    return members.size == 1 && members.values.first() == RemoteControlJsonValue.Object(emptyMap())
}

private fun mergeObject(
    members: Map<String, RemoteControlJsonValue>,
    patchMembers: Map<String, RemoteControlJsonValue>,
): RemoteControlJsonValue? {
    val merged = members.toMutableMap()
    for ((name, patchMember) in patchMembers) {
        val member = remoteControlMergePatch(merged[name] ?: RemoteControlJsonValue.Null, patchMember)
            ?: return null
        merged[name] = member
    }
    return RemoteControlJsonValue.Object(merged)
}

private fun mergeArray(
    elements: List<RemoteControlJsonValue>,
    patchElements: List<RemoteControlJsonValue>,
): RemoteControlJsonValue? {
    val key = listOf("id", "type").firstOrNull { key ->
        elements.all { elementId(it, key) != null }
    }
    if (elements.isEmpty() || key == null) {
        return RemoteControlJsonValue.Array(patchElements)
    }
    val ids = elements.mapNotNull { elementId(it, key) }
    val patchIds = patchElements.mapNotNull { elementId(it, key) }
    if (patchIds.size != patchElements.size || patchIds.toSet().size != patchIds.size) {
        return null
    }
    val mergedElements = mutableListOf<RemoteControlJsonValue>()
    for ((id, patchElement) in patchIds.zip(patchElements)) {
        val index = ids.indexOf(id)
        if (index == -1) {
            mergedElements.add(patchElement)
            continue
        }
        val element = remoteControlMergePatch(elements[index], patchElement) ?: return null
        mergedElements.add(element)
    }
    return RemoteControlJsonValue.Array(mergedElements)
}

private fun elementId(element: RemoteControlJsonValue, key: String): String? {
    val members = (element as? RemoteControlJsonValue.Object)?.value ?: return null
    val id = (members[key] as? RemoteControlJsonValue.String)?.value ?: return null
    return id
}

inline fun <reified T> remoteControlPatched(`object`: T, patch: RemoteControlJsonValue): T? {
    if (patch !is RemoteControlJsonValue.Object) {
        return null
    }
    val value = jsonValue(`object`) ?: return null
    val merged = remoteControlMergePatch(value, patch) ?: return null
    val element = runCatching { remoteControlJsonValueToJsonElement(merged) }.getOrNull() ?: return null
    val patched = runCatching {
        codableJson.decodeFromJsonElement(serializer<T>(), element)
    }.getOrNull() ?: return null
    val patchedValue = jsonValue(patched) ?: return null
    if (!isKept(merged, patchedValue)) {
        return null
    }
    return patched
}

@PublishedApi
internal inline fun <reified T> jsonValue(`object`: T): RemoteControlJsonValue? {
    val element = runCatching {
        codableJson.encodeToJsonElement(serializer<T>(), `object`)
    }.getOrNull() ?: return null
    return runCatching {
        remoteControlJsonValueFromJsonElement(element)
    }.getOrNull()
}

@PublishedApi
internal fun isKept(value: RemoteControlJsonValue, decoded: RemoteControlJsonValue): Boolean {
    return when {
        value is RemoteControlJsonValue.Object && decoded is RemoteControlJsonValue.Object ->
            value.value.all { (name, member) ->
                isKept(member, decoded.value[name] ?: RemoteControlJsonValue.Null)
            }
        value is RemoteControlJsonValue.Array && decoded is RemoteControlJsonValue.Array ->
            value.value.size == decoded.value.size &&
                value.value.zip(decoded.value).all { (first, second) -> isKept(first, second) }
        value is RemoteControlJsonValue.Number && decoded is RemoteControlJsonValue.Number ->
            value.value == decoded.value || value.value.toFloat() == decoded.value.toFloat()
        else -> value == decoded
    }
}

@PublishedApi
internal fun remoteControlJsonValueToJsonElement(value: RemoteControlJsonValue): JsonElement {
    return when (value) {
        is RemoteControlJsonValue.Null -> JsonNull
        is RemoteControlJsonValue.Bool -> JsonPrimitive(value.value)
        is RemoteControlJsonValue.Number -> doubleToJsonPrimitive(value.value)
        is RemoteControlJsonValue.String -> JsonPrimitive(value.value)
        is RemoteControlJsonValue.Array -> JsonArray(
            value.value.map { remoteControlJsonValueToJsonElement(it) },
        )
        is RemoteControlJsonValue.Object -> JsonObject(
            value.value.mapValues { remoteControlJsonValueToJsonElement(it.value) },
        )
    }
}

@PublishedApi
internal fun remoteControlJsonValueFromJsonElement(element: JsonElement): RemoteControlJsonValue {
    return when (element) {
        JsonNull -> RemoteControlJsonValue.Null
        is JsonObject -> RemoteControlJsonValue.Object(
            element.mapValues { remoteControlJsonValueFromJsonElement(it.value) },
        )
        is JsonArray -> RemoteControlJsonValue.Array(
            element.map { remoteControlJsonValueFromJsonElement(it) },
        )
        is JsonPrimitive -> {
            if (element.isString) {
                RemoteControlJsonValue.String(element.content)
            } else {
                element.booleanOrNull?.let { RemoteControlJsonValue.Bool(it) }
                    ?: RemoteControlJsonValue.Number(element.content.toDouble())
            }
        }
    }
}

private fun doubleToJsonPrimitive(value: Double): JsonPrimitive {
    if (value.toLong().toDouble() == value) {
        return JsonPrimitive(value.toLong())
    }
    return JsonPrimitive(value)
}
