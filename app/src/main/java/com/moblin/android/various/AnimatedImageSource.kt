package com.moblin.android.various

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Movie
import com.moblin.android.platform.coregraphics.CGSize

private class AnimatedImageSourceParsed(
    val width: Int,
    val height: Int,
    val durations: List<Double>,
)

private fun animatedImageDefaultFrameDuration(): Double = 0.1

private fun animatedImageClampFrameDuration(duration: Double): Double =
    if (duration < 0.011) 0.1 else duration

private fun animatedImageAsciiMatches(data: ByteArray, offset: Int, text: String): Boolean {
    if (offset < 0 || offset + text.length > data.size) {
        return false
    }
    for (i in text.indices) {
        if ((data[offset + i].toInt() and 0xFF) != text[i].code) {
            return false
        }
    }
    return true
}

private fun animatedImageReadLe16(data: ByteArray, offset: Int): Int {
    if (offset < 0 || offset + 2 > data.size) {
        return 0
    }
    return (data[offset].toInt() and 0xFF) or
        ((data[offset + 1].toInt() and 0xFF) shl 8)
}

private fun animatedImageReadLe24(data: ByteArray, offset: Int): Int {
    if (offset < 0 || offset + 3 > data.size) {
        return 0
    }
    return (data[offset].toInt() and 0xFF) or
        ((data[offset + 1].toInt() and 0xFF) shl 8) or
        ((data[offset + 2].toInt() and 0xFF) shl 16)
}

private fun animatedImageReadBe16(data: ByteArray, offset: Int): Int {
    if (offset < 0 || offset + 2 > data.size) {
        return 0
    }
    return ((data[offset].toInt() and 0xFF) shl 8) or
        (data[offset + 1].toInt() and 0xFF)
}

private fun animatedImageReadUInt32Le(data: ByteArray, offset: Int): Long {
    if (offset < 0 || offset + 4 > data.size) {
        return 0L
    }
    return (data[offset].toLong() and 0xFF) or
        ((data[offset + 1].toLong() and 0xFF) shl 8) or
        ((data[offset + 2].toLong() and 0xFF) shl 16) or
        ((data[offset + 3].toLong() and 0xFF) shl 24)
}

private fun animatedImageReadUInt32Be(data: ByteArray, offset: Int): Long {
    if (offset < 0 || offset + 4 > data.size) {
        return 0L
    }
    return ((data[offset].toLong() and 0xFF) shl 24) or
        ((data[offset + 1].toLong() and 0xFF) shl 16) or
        ((data[offset + 2].toLong() and 0xFF) shl 8) or
        (data[offset + 3].toLong() and 0xFF)
}

private fun animatedImageSkipGifSubBlocks(data: ByteArray, start: Int): Int {
    var pos = start
    while (pos < data.size) {
        val size = data[pos].toInt() and 0xFF
        if (size == 0) {
            return pos + 1
        }
        pos += 1 + size
    }
    return pos
}

private fun animatedImageParseGif(data: ByteArray): AnimatedImageSourceParsed? {
    if (data.size < 13 || !animatedImageAsciiMatches(data, 0, "GIF")) {
        return null
    }
    val width = animatedImageReadLe16(data, 6)
    val height = animatedImageReadLe16(data, 8)
    if (width <= 0 || height <= 0) {
        return null
    }
    val packed = data[10].toInt() and 0xFF
    var pos = 13
    if ((packed and 0x80) != 0) {
        pos += 3 * (1 shl ((packed and 0x07) + 1))
    }
    val durations = mutableListOf<Double>()
    var delay = 0.0
    var ended = false
    while (pos < data.size && !ended) {
        when (data[pos].toInt() and 0xFF) {
            0x21 -> {
                if (pos + 2 > data.size) {
                    break
                }
                val label = data[pos + 1].toInt() and 0xFF
                pos += 2
                if (label == 0xF9) {
                    if (pos < data.size) {
                        val blockSize = data[pos].toInt() and 0xFF
                        if (blockSize >= 4 && pos + 4 <= data.size) {
                            delay = animatedImageReadLe16(data, pos + 2) / 100.0
                        }
                        pos += 1 + blockSize
                    }
                }
                pos = animatedImageSkipGifSubBlocks(data, pos)
            }
            0x2C -> {
                if (pos + 10 > data.size) {
                    break
                }
                val imagePacked = data[pos + 9].toInt() and 0xFF
                pos += 10
                if ((imagePacked and 0x80) != 0) {
                    pos += 3 * (1 shl ((imagePacked and 0x07) + 1))
                }
                pos += 1
                pos = animatedImageSkipGifSubBlocks(data, pos)
                durations.add(animatedImageClampFrameDuration(delay))
                delay = 0.0
            }
            0x3B -> ended = true
            else -> ended = true
        }
    }
    if (durations.isEmpty()) {
        return null
    }
    return AnimatedImageSourceParsed(width, height, durations)
}

private fun animatedImageParseWebP(data: ByteArray): AnimatedImageSourceParsed? {
    if (data.size < 12 || !animatedImageAsciiMatches(data, 0, "RIFF") || !animatedImageAsciiMatches(data, 8, "WEBP")) {
        return null
    }
    var width = 0
    var height = 0
    val durations = mutableListOf<Double>()
    var pos = 12
    while (pos + 8 <= data.size) {
        val fourcc = String(data, pos, 4, Charsets.US_ASCII)
        val chunkSize = animatedImageReadUInt32Le(data, pos + 4)
        val payload = pos + 8
        if (payload + chunkSize + 4L > data.size.toLong()) {
            break
        }
        val size = chunkSize.toInt()
        when (fourcc) {
            "VP8X" -> {
                if (size >= 10) {
                    width = animatedImageReadLe24(data, payload + 4) + 1
                    height = animatedImageReadLe24(data, payload + 7) + 1
                }
            }
            "VP8 " -> {
                if (width <= 0 && size >= 10) {
                    width = animatedImageReadLe16(data, payload + 6) and 0x3FFF
                    height = animatedImageReadLe16(data, payload + 8) and 0x3FFF
                }
            }
            "VP8L" -> {
                if (width <= 0 && size >= 5) {
                    val bits = animatedImageReadUInt32Le(data, payload + 1)
                    width = (bits and 0x3FFFL).toInt() + 1
                    height = ((bits shr 14) and 0x3FFFL).toInt() + 1
                }
            }
            "ANMF" -> {
                if (size >= 16) {
                    val durationMs = animatedImageReadLe24(data, payload + 12)
                    durations.add(animatedImageClampFrameDuration(durationMs / 1000.0))
                }
            }
        }
        val next = payload.toLong() + chunkSize + (chunkSize and 1L)
        if (next > Int.MAX_VALUE) {
            break
        }
        pos = next.toInt()
    }
    if (width <= 0 || height <= 0) {
        return null
    }
    if (durations.isEmpty()) {
        durations.add(animatedImageDefaultFrameDuration())
    }
    return AnimatedImageSourceParsed(width, height, durations)
}

private fun animatedImageParsePng(data: ByteArray): AnimatedImageSourceParsed? {
    if (data.size < 8) {
        return null
    }
    val signature = intArrayOf(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    for (i in signature.indices) {
        if ((data[i].toInt() and 0xFF) != signature[i]) {
            return null
        }
    }
    var width = 0
    var height = 0
    val durations = mutableListOf<Double>()
    var pos = 8
    var ended = false
    while (pos + 8 <= data.size && !ended) {
        val length = animatedImageReadUInt32Be(data, pos)
        val payload = pos + 8
        if (payload + length + 4L > data.size.toLong()) {
            break
        }
        val type = String(data, pos + 4, 4, Charsets.US_ASCII)
        val size = length.toInt()
        when (type) {
            "IHDR" -> {
                if (size >= 8) {
                    width = animatedImageReadUInt32Be(data, payload).toInt()
                    height = animatedImageReadUInt32Be(data, payload + 4).toInt()
                }
            }
            "fcTL" -> {
                if (size >= 26) {
                    val numerator = animatedImageReadBe16(data, payload + 20)
                    val denominator = animatedImageReadBe16(data, payload + 22)
                    val seconds = if (denominator == 0) {
                        numerator / 100.0
                    } else {
                        numerator.toDouble() / denominator.toDouble()
                    }
                    durations.add(animatedImageClampFrameDuration(seconds))
                }
            }
            "IEND" -> ended = true
        }
        pos = payload + size + 4
    }
    if (width <= 0 || height <= 0) {
        return null
    }
    if (durations.isEmpty()) {
        durations.add(animatedImageDefaultFrameDuration())
    }
    return AnimatedImageSourceParsed(width, height, durations)
}

private fun animatedImageParseStatic(data: ByteArray): AnimatedImageSourceParsed? {
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    BitmapFactory.decodeByteArray(data, 0, data.size, options)
    if (options.outWidth <= 0 || options.outHeight <= 0) {
        return null
    }
    return AnimatedImageSourceParsed(
        options.outWidth,
        options.outHeight,
        listOf(animatedImageDefaultFrameDuration())
    )
}

private fun animatedImageParse(data: ByteArray): AnimatedImageSourceParsed? {
    animatedImageParseGif(data)?.let { return it }
    animatedImageParseWebP(data)?.let { return it }
    animatedImageParsePng(data)?.let { return it }
    return animatedImageParseStatic(data)
}

class AnimatedImageSource internal constructor(
    private val data: ByteArray,
    val size: CGSize,
    val durations: List<Double>,
) {
    val frameCount: Int
        get() = durations.size

    fun frame(at: Int): Bitmap? {
        if (at < 0 || at >= frameCount) {
            return null
        }
        if (at == 0) {
            val first = BitmapFactory.decodeByteArray(data, 0, data.size)
            if (first != null) {
                return first
            }
        }
        if (animatedImageAsciiMatches(data, 0, "GIF")) {
            return gifFrame(at)
        }
        return null
    }

    @Suppress("DEPRECATION")
    private fun gifFrame(index: Int): Bitmap? {
        val movie = Movie.decodeByteArray(data, 0, data.size) ?: return null
        var time = 0.0
        for (i in 0 until index) {
            time += durations[i]
        }
        movie.setTime((time * 1000.0).toInt())
        val width = size.width.toInt()
        val height = size.height.toInt()
        if (width <= 0 || height <= 0) {
            return null
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        movie.draw(canvas, 0f, 0f)
        return bitmap
    }
}

fun AnimatedImageSource(data: ByteArray): AnimatedImageSource? {
    val parsed = animatedImageParse(data) ?: return null
    return AnimatedImageSource(data, CGSize(parsed.width, parsed.height), parsed.durations)
}
