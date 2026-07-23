package xyz.ssfdre38.haven.cardstudio.data.parser

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.serialization.json.Json
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardContainer
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.util.zip.CRC32
import java.util.zip.Inflater

object TavernCardParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    /**
     * Parses a Tavern Card V2/V3 from a PNG image stream or JSON file stream.
     */
    fun parseCard(inputStream: InputStream): TavernCardV2? {
        val bytes = inputStream.readBytes()
        if (bytes.size < 8) return null

        // Check if it's a PNG file (PNG magic signature: 89 50 4E 47 0D 0A 1A 0A)
        val isPng = bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
                    bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()

        return if (isPng) {
            parsePngChunks(bytes)
        } else {
            // Assume raw JSON text
            parseJsonText(String(bytes, StandardCharsets.UTF_8))
        }
    }

    private fun parsePngChunks(bytes: ByteArray): TavernCardV2? {
        var offset = 8 // Skip 8-byte PNG header
        while (offset + 8 <= bytes.size) {
            val length = ByteBuffer.wrap(bytes, offset, 4).int
            val type = String(bytes, offset + 4, 4, StandardCharsets.US_ASCII)
            val dataOffset = offset + 8

            if (dataOffset + length > bytes.size) break

            if (type == "tEXt" || type == "zTXt" || type == "iTXt") {
                val chunkData = bytes.copyOfRange(dataOffset, dataOffset + length)
                val card = parseMetadataChunk(type, chunkData)
                if (card != null) return card
            }

            if (type == "IEND") break
            offset += 12 + length // 4(len) + 4(type) + len + 4(crc)
        }
        return null
    }

    private fun parseMetadataChunk(chunkType: String, data: ByteArray): TavernCardV2? {
        val nullPos = data.indexOf(0.toByte())
        if (nullPos <= 0) return null

        val keyword = String(data, 0, nullPos, StandardCharsets.US_ASCII)
        if (keyword != "chara" && keyword != "ccv3") return null

        return try {
            val textData = when (chunkType) {
                "tEXt" -> {
                    String(data, nullPos + 1, data.size - (nullPos + 1), StandardCharsets.ISO_8859_1)
                }
                "zTXt" -> {
                    val compMethod = data[nullPos + 1]
                    val compressed = data.copyOfRange(nullPos + 2, data.size)
                    val inflater = Inflater()
                    inflater.setInput(compressed)
                    val outStream = ByteArrayOutputStream()
                    val buffer = ByteArray(1024)
                    while (!inflater.finished()) {
                        val count = inflater.inflate(buffer)
                        if (count == 0) break
                        outStream.write(buffer, 0, count)
                    }
                    inflater.end()
                    outStream.toString("UTF-8")
                }
                else -> return null
            }

            // Decode base64 payload to JSON string
            val rawJsonBytes = Base64.decode(textData.trim(), Base64.DEFAULT)
            val jsonString = String(rawJsonBytes, StandardCharsets.UTF_8)
            parseJsonText(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun parseJsonText(jsonStr: String): TavernCardV2? {
        return try {
            // First try parsing as full V2 container: {"spec": "chara_card_v2", "data": {...}}
            val container = json.decodeFromString<TavernCardContainer>(jsonStr)
            container.data
        } catch (e: Exception) {
            try {
                // Fallback: try parsing directly as TavernCardV2 object
                json.decodeFromString<TavernCardV2>(jsonStr)
            } catch (e2: Exception) {
                null
            }
        }
    }

    /**
     * Encodes a TavernCardV2 object into a PNG image's 'chara' tEXt chunk.
     */
    fun embedCardInPng(originalPngBytes: ByteArray, card: TavernCardV2): ByteArray {
        val container = TavernCardContainer(data = card)
        val jsonString = json.encodeToString(TavernCardContainer.serializer(), container)
        val base64Payload = Base64.encodeToString(jsonString.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)

        // Build tEXt chunk bytes: "chara\0" + base64Payload
        val keywordBytes = "chara".toByteArray(StandardCharsets.US_ASCII)
        val payloadBytes = base64Payload.toByteArray(StandardCharsets.ISO_8859_1)

        val chunkData = ByteArray(keywordBytes.size + 1 + payloadBytes.size)
        System.arraycopy(keywordBytes, 0, chunkData, 0, keywordBytes.size)
        chunkData[keywordBytes.size] = 0 // null separator
        System.arraycopy(payloadBytes, 0, chunkData, keywordBytes.size + 1, payloadBytes.size)

        // Build complete tEXt chunk: length(4) + "tEXt"(4) + chunkData + crc(4)
        val chunkTypeBytes = "tEXt".toByteArray(StandardCharsets.US_ASCII)
        val crc = CRC32()
        crc.update(chunkTypeBytes)
        crc.update(chunkData)
        val crcValue = crc.value.toInt()

        val fullChunk = ByteArray(4 + 4 + chunkData.size + 4)
        ByteBuffer.wrap(fullChunk).apply {
            putInt(chunkData.size)
            put(chunkTypeBytes)
            put(chunkData)
            putInt(crcValue)
        }

        // Insert fullChunk right before IHDR or right after IHDR in original PNG
        val outStream = ByteArrayOutputStream()

        var offset = 8
        outStream.write(originalPngBytes, 0, 8) // Write PNG magic header

        var inserted = false
        while (offset + 8 <= originalPngBytes.size) {
            val length = ByteBuffer.wrap(originalPngBytes, offset, 4).int
            val type = String(originalPngBytes, offset + 4, 4, StandardCharsets.US_ASCII)
            val chunkTotalLen = 12 + length

            // Skip any existing 'chara' or 'ccv3' chunks to replace them
            if (type == "tEXt" || type == "zTXt") {
                val chunkKey = String(originalPngBytes, offset + 8, minOf(6, length), StandardCharsets.US_ASCII)
                if (chunkKey.startsWith("chara") || chunkKey.startsWith("ccv3")) {
                    offset += chunkTotalLen
                    continue
                }
            }

            outStream.write(originalPngBytes, offset, chunkTotalLen)
            offset += chunkTotalLen

            if (type == "IHDR" && !inserted) {
                outStream.write(fullChunk)
                inserted = true
            }

            if (type == "IEND") break
        }

        if (!inserted) {
            outStream.write(fullChunk)
        }

        return outStream.toByteArray()
    }

    /**
     * Serializes TavernCardV2 to JSON string.
     */
    fun exportToJson(card: TavernCardV2): String {
        val container = TavernCardContainer(data = card)
        return json.encodeToString(TavernCardContainer.serializer(), container)
    }
}
