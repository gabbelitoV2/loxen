package com.moblin.android.platform.codable

import android.util.Base64
import android.util.Xml
import java.io.ByteArrayInputStream
import org.xmlpull.v1.XmlPullParser

object PropertyListSerialization {
    private const val HEADER = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
        "<!DOCTYPE plist PUBLIC \"-//Apple//DTD PLIST 1.0//EN\" " +
        "\"http://www.apple.com/DTDs/PropertyList-1.0.dtd\">\n" +
        "<plist version=\"1.0\">\n"

    fun data(fromPropertyList: Any): ByteArray {
        val output = StringBuilder(HEADER)
        write(output, fromPropertyList)
        output.append("</plist>\n")
        return output.toString().toByteArray()
    }

    fun propertyList(from: ByteArray): Any {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(from), "UTF-8")
        parser.nextTag()
        parser.require(XmlPullParser.START_TAG, null, "plist")
        parser.nextTag()
        return read(parser)
    }

    private fun write(output: StringBuilder, value: Any?) {
        when (value) {
            is String -> element(output, "string", value)
            is Boolean -> output.append(if (value) "<true/>\n" else "<false/>\n")
            is Byte, is Short, is Int, is Long -> element(output, "integer", value.toString())
            is Float, is Double -> element(output, "real", value.toString())
            is ByteArray -> element(output, "data", Base64.encodeToString(value, Base64.NO_WRAP))
            is List<*> -> {
                output.append("<array>\n")
                value.forEach { write(output, it) }
                output.append("</array>\n")
            }
            is Map<*, *> -> {
                output.append("<dict>\n")
                for ((key, item) in value) {
                    element(output, "key", requireNotNull(key as? String))
                    write(output, item)
                }
                output.append("</dict>\n")
            }
            else -> throw IllegalArgumentException("Not a property list value")
        }
    }

    private fun element(output: StringBuilder, name: String, text: String) {
        val escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        output.append('<').append(name).append('>').append(escaped).append("</").append(name).append(">\n")
    }

    private fun read(parser: XmlPullParser): Any {
        parser.require(XmlPullParser.START_TAG, null, null)
        return when (parser.name) {
            "string" -> parser.nextText()
            "integer" -> {
                val number = parser.nextText().trim().toLong()
                if (number in Int.MIN_VALUE..Int.MAX_VALUE) number.toInt() else number
            }
            "real" -> parser.nextText().trim().toDouble()
            "data" -> Base64.decode(parser.nextText(), Base64.DEFAULT)
            "true" -> {
                parser.nextText()
                true
            }
            "false" -> {
                parser.nextText()
                false
            }
            "array" -> {
                val items = mutableListOf<Any>()
                while (parser.nextTag() == XmlPullParser.START_TAG) {
                    items.add(read(parser))
                }
                items
            }
            "dict" -> {
                val items = mutableMapOf<String, Any>()
                while (parser.nextTag() == XmlPullParser.START_TAG) {
                    parser.require(XmlPullParser.START_TAG, null, "key")
                    val key = parser.nextText()
                    parser.nextTag()
                    items[key] = read(parser)
                }
                items
            }
            else -> throw IllegalArgumentException("Unknown property list element ${parser.name}")
        }
    }
}
