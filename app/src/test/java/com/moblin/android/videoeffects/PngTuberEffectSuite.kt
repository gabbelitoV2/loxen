package com.moblin.android.videoeffects

import android.graphics.Bitmap
import com.moblin.android.platform.coregraphics.CGColorSpaceCreateDeviceRGB
import com.moblin.android.platform.coregraphics.CGContext
import com.moblin.android.platform.coregraphics.CGImageAlphaInfo
import com.moblin.android.platform.coregraphics.CGSize
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Base64
import java.util.UUID
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals

data class PngTuberTestLayer(
    val width: Int,
    val height: Int,
    val costumeLayers: List<Int>,
)

private fun makePng(width: Int, height: Int): ByteArray {
    val context = CGContext(
        data = null,
        width = width,
        height = height,
        bitsPerComponent = 8,
        bytesPerRow = 0,
        space = CGColorSpaceCreateDeviceRGB(),
        bitmapInfo = CGImageAlphaInfo.premultipliedLast.rawValue,
    )!!
    val image = context.makeImage()!!
    val output = ByteArrayOutputStream()
    image.compress(Bitmap.CompressFormat.PNG, 100, output)
    return output.toByteArray()
}

private fun makeModel(layers: List<PngTuberTestLayer>): File {
    val model = buildJsonObject {
        for ((index, layer) in layers.withIndex()) {
            put(
                index.toString(),
                buildJsonObject {
                    put("costumeLayers", layer.costumeLayers.toString())
                    put("identification", index)
                    put("imageData", Base64.getEncoder().encodeToString(makePng(layer.width, layer.height)))
                    put("offset", "Vector2(0, 0)")
                    put("parentId", JsonNull)
                    put("pos", "Vector2(0, 0)")
                    put("showBlink", 0)
                    put("showTalk", 0)
                    put("zindex", index)
                },
            )
        }
    }
    val url = File(System.getProperty("java.io.tmpdir") ?: ".", "${UUID.randomUUID()}.save")
    url.writeText(model.toString())
    return url
}

private val costume1 = listOf(1, 0, 0, 0, 0, 0, 0, 0, 0, 0)
private val costume2 = listOf(0, 1, 0, 0, 0, 0, 0, 0, 0, 0)

data class PngTuberContentSizeCase(
    val name: String,
    val layers: List<PngTuberTestLayer>,
    val expected: CGSize?,
) {
    val testDescription: String
        get() = name
}

@RunWith(RobolectricTestRunner::class)
class PngTuberEffectSuite {
    @Test
    fun contentSize() {
        val cases = listOf(
            PngTuberContentSizeCase(
                name = "Single layer",
                layers = listOf(
                    PngTuberTestLayer(
                        width = 300,
                        height = 400,
                        costumeLayers = costume1,
                    ),
                ),
                expected = CGSize(width = 300.0, height = 400.0),
            ),
            PngTuberContentSizeCase(
                name = "Largest width and height of layers",
                layers = listOf(
                    PngTuberTestLayer(
                        width = 300,
                        height = 100,
                        costumeLayers = costume1,
                    ),
                    PngTuberTestLayer(
                        width = 200,
                        height = 500,
                        costumeLayers = costume1,
                    ),
                ),
                expected = CGSize(width = 300.0, height = 500.0),
            ),
            PngTuberContentSizeCase(
                name = "Other costume layers ignored",
                layers = listOf(
                    PngTuberTestLayer(
                        width = 300,
                        height = 300,
                        costumeLayers = costume1,
                    ),
                    PngTuberTestLayer(
                        width = 900,
                        height = 900,
                        costumeLayers = costume2,
                    ),
                ),
                expected = CGSize(width = 300.0, height = 300.0),
            ),
            PngTuberContentSizeCase(
                name = "No layers in costume",
                layers = listOf(
                    PngTuberTestLayer(
                        width = 300,
                        height = 300,
                        costumeLayers = costume2,
                    ),
                ),
                expected = null,
            ),
        )
        for (testCase in cases) {
            val model = makeModel(testCase.layers)
            try {
                assertEquals(
                    testCase.expected,
                    PngTuberEffect(model = model.path, costume = 1).contentSize,
                )
            } finally {
                model.delete()
            }
        }
    }
}
