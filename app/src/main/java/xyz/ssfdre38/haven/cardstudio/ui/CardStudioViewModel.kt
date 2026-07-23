package xyz.ssfdre38.haven.cardstudio.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.ssfdre38.haven.cardstudio.data.model.HavenCardExtensions
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import xyz.ssfdre38.haven.cardstudio.data.network.HavenApiClient
import xyz.ssfdre38.haven.cardstudio.data.parser.TavernCardParser
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class CardStudioViewModel : ViewModel() {

    private val _cardState = MutableStateFlow(TavernCardV2())
    val cardState: StateFlow<TavernCardV2> = _cardState.asStateFlow()

    private val _avatarBitmap = MutableStateFlow<Bitmap?>(null)
    val avatarBitmap: StateFlow<Bitmap?> = _avatarBitmap.asStateFlow()

    private val _tokenCount = MutableStateFlow(0)
    val tokenCount: StateFlow<Int> = _tokenCount.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    fun updateCard(transform: (TavernCardV2) -> TavernCardV2) {
        _cardState.value = transform(_cardState.value)
        recalculateTokens()
    }

    fun updateExtensions(transform: (HavenCardExtensions) -> HavenCardExtensions) {
        val currentExt = _cardState.value.extensions
        _cardState.value = _cardState.value.copy(extensions = transform(currentExt))
        recalculateTokens()
    }

    fun setAvatarBitmap(bitmap: Bitmap) {
        _avatarBitmap.value = bitmap
    }

    fun loadCardFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val bytes = inputStream.readBytes()
                    val card = TavernCardParser.parseCard(bytes.inputStream())
                    if (card != null) {
                        _cardState.value = card
                        recalculateTokens()

                        // Try decoding bitmap if it's a PNG
                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        if (bitmap != null) {
                            _avatarBitmap.value = bitmap
                        }
                        _statusMessage.value = "Loaded card: ${card.name}"
                    } else {
                        _statusMessage.value = "Failed to parse card metadata"
                    }
                }
            } catch (e: Exception) {
                _statusMessage.value = "Error loading file: ${e.message}"
            }
        }
    }

    fun exportPngCard(context: Context, outputStream: java.io.OutputStream): Boolean {
        return try {
            val bitmap = _avatarBitmap.value ?: createDefaultPlaceholderBitmap()
            val pngOut = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, pngOut)
            val rawPngBytes = pngOut.toByteArray()

            val finalPngBytes = TavernCardParser.embedCardInPng(rawPngBytes, _cardState.value)
            outputStream.write(finalPngBytes)
            outputStream.flush()
            _statusMessage.value = "Exported PNG card successfully"
            true
        } catch (e: Exception) {
            _statusMessage.value = "Export failed: ${e.message}"
            false
        }
    }

    fun exportJsonCard(): String {
        return TavernCardParser.exportToJson(_cardState.value)
    }

    fun aiAssistGenerateField(
        serverUrl: String,
        token: String,
        fieldToGenerate: String,
        conceptPrompt: String
    ) {
        if (serverUrl.isBlank() || token.isBlank()) {
            _statusMessage.value = "Server URL & Token required for AI Assist"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isGenerating.value = true
            _statusMessage.value = "Drafting $fieldToGenerate..."

            val systemInstruction = when (fieldToGenerate) {
                "personality" -> "Write a detailed, nuanced character personality block for a SillyTavern card based on this concept: $conceptPrompt. Include traits, likes/dislikes, communication style, and psychological depth. Output ONLY the personality text."
                "scenario" -> "Write a vivid, engaging roleplay scenario for a SillyTavern card based on this concept: $conceptPrompt. Output ONLY the scenario text."
                "firstMessage" -> "Write a captivating, immersive opening first message for this character: ${_cardState.value.name}. Concept: $conceptPrompt. Use natural dialogue and actions. Output ONLY the first message text."
                "systemPrompt" -> "Write a custom system prompt and behavioral guidelines for this companion: ${_cardState.value.name}. Concept: $conceptPrompt. Output ONLY the system prompt text."
                else -> "Generate character details for: $conceptPrompt"
            }

            val result = HavenApiClient.generatePrompt(serverUrl, token, systemInstruction)
            _isGenerating.value = false

            result.onSuccess { text ->
                when (fieldToGenerate) {
                    "personality" -> updateCard { it.copy(personality = text) }
                    "scenario" -> updateCard { it.copy(scenario = text) }
                    "firstMessage" -> updateCard { it.copy(firstMessage = text) }
                    "systemPrompt" -> updateCard { it.copy(systemPrompt = text) }
                }
                _statusMessage.value = "Generated $fieldToGenerate!"
            }.onFailure { err ->
                _statusMessage.value = "AI generation failed: ${err.message}"
            }
        }
    }

    fun generateAvatarArtwork(serverUrl: String, token: String, artDescription: String) {
        if (serverUrl.isBlank() || token.isBlank()) {
            _statusMessage.value = "Server URL & Token required for AI Portrait"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isGenerating.value = true
            _statusMessage.value = "Generating character portrait..."

            val desc = artDescription.ifBlank { "${_cardState.value.name}, ${_cardState.value.description}" }
            val result = HavenApiClient.generateAvatarArtwork(serverUrl, token, desc)
            _isGenerating.value = false

            result.onSuccess { imgUrl ->
                try {
                    val url = java.net.URL(imgUrl)
                    val bitmap = BitmapFactory.decodeStream(url.openStream())
                    if (bitmap != null) {
                        _avatarBitmap.value = bitmap
                        _statusMessage.value = "Portrait generated!"
                    }
                } catch (e: Exception) {
                    _statusMessage.value = "Failed to load generated portrait image"
                }
            }.onFailure { err ->
                _statusMessage.value = "Portrait generation failed: ${err.message}"
            }
        }
    }

    fun deployToHavenServer(serverUrl: String, token: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isGenerating.value = true
            _statusMessage.value = "Deploying card to Haven Server..."

            val jsonStr = exportJsonCard()
            val result = HavenApiClient.deployCompanion(serverUrl, token, _cardState.value, jsonStr)
            _isGenerating.value = false

            result.onSuccess {
                _statusMessage.value = "Successfully deployed ${_cardState.value.name} to Haven Server!"
            }.onFailure { err ->
                _statusMessage.value = "Deploy failed: ${err.message}"
            }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    private fun recalculateTokens() {
        val c = _cardState.value
        val fullText = "${c.name} ${c.description} ${c.personality} ${c.scenario} ${c.firstMessage} ${c.alternateGreetings.joinToString(" ")} ${c.messageExample} ${c.systemPrompt} ${c.postHistoryInstructions}"
        // Approx 1 token per 4 characters
        _tokenCount.value = (fullText.length / 4)
    }

    private fun createDefaultPlaceholderBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#1e1b4b")
        }
        canvas.drawRect(0f, 0f, 512f, 512f, paint)

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#c084fc")
            textSize = 64f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        val initial = _cardState.value.name.take(1).uppercase().ifBlank { "H" }
        canvas.drawText(initial, 256f, 280f, textPaint)
        return bmp
    }
}
