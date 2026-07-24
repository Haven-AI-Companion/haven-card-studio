package xyz.ssfdre38.haven.cardstudio.ui.tabs

import android.content.Context
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.ssfdre38.haven.cardstudio.data.model.KokoroVoice
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import xyz.ssfdre38.haven.cardstudio.data.network.HavenApiClient
import xyz.ssfdre38.haven.cardstudio.ui.screens.HavenTextField
import java.io.File

@Composable
fun VoiceSamplerTab(
    card: TavernCardV2,
    onCardUpdated: (TavernCardV2) -> Unit,
    serverUrl: String,
    token: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var voices by remember { mutableStateOf<List<KokoroVoice>>(emptyList()) }
    var isLoadingVoices by remember { mutableStateOf(false) }
    var selectedVoiceId by remember { mutableStateOf(card.extensions.voiceId.ifBlank { "af_sarah" }) }
    var sampleText by remember { mutableStateOf(card.firstMessage.ifBlank { "Hello there! I am excited to chat with you in Haven." }) }
    var isGeneratingAudio by remember { mutableStateOf(false) }
    var isPlayingAudio by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var statusMessage by remember { mutableStateOf("") }

    val defaultVoices = remember {
        listOf(
            KokoroVoice("af_sarah", "Sarah (Female, Kokoro)", "kokoro"),
            KokoroVoice("af_bella", "Bella (Female, Kokoro)", "kokoro"),
            KokoroVoice("af_nicole", "Nicole (Female, Kokoro)", "kokoro"),
            KokoroVoice("af_sky", "Sky (Female, Kokoro)", "kokoro"),
            KokoroVoice("am_adam", "Adam (Male, Kokoro)", "kokoro"),
            KokoroVoice("am_michael", "Michael (Male, Kokoro)", "kokoro"),
            KokoroVoice("bf_emma", "Emma (Female UK, Kokoro)", "kokoro"),
            KokoroVoice("bf_isabella", "Isabella (Female UK, Kokoro)", "kokoro"),
            KokoroVoice("bm_george", "George (Male UK, Kokoro)", "kokoro")
        )
    }

    LaunchedEffect(serverUrl) {
        if (serverUrl.isNotBlank()) {
            isLoadingVoices = true
            val result = HavenApiClient.fetchVoices(serverUrl, token)
            result.onSuccess { list ->
                if (list.isNotEmpty()) voices = list
                else voices = defaultVoices
            }.onFailure {
                voices = defaultVoices
            }
            isLoadingVoices = false
        } else {
            voices = defaultVoices
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Kokoro TTS Voice Sampler",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Select & preview companion voice model",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            IconButton(
                onClick = {
                    scope.launch {
                        isLoadingVoices = true
                        val res = HavenApiClient.fetchVoices(serverUrl, token)
                        res.onSuccess { voices = it.ifEmpty { defaultVoices } }
                        res.onFailure { voices = defaultVoices }
                        isLoadingVoices = false
                    }
                }
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.LightGray)
            }
        }

        // Active Voice Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2638)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Selected Card Voice", fontSize = 12.sp, color = Color(0xFFA855F7), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(selectedVoiceId, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Sample Text
        Text("Sample Greeting Text", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        HavenTextField(
            value = sampleText,
            onValueChange = { sampleText = it },
            label = "Sample Text to Synthesize",
            singleLine = false,
            modifier = Modifier.fillMaxWidth()
        )

        // Action Row: Play Audio & Assign to Card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        isGeneratingAudio = true
                        statusMessage = "Synthesizing sample audio..."
                        val cacheFile = File(context.cacheBufferDir(), "voice_sample.wav")
                        val res = HavenApiClient.speakSample(serverUrl, token, selectedVoiceId, sampleText, cacheFile)
                        isGeneratingAudio = false

                        res.onSuccess { file ->
                            statusMessage = "Playing audio sample..."
                            mediaPlayer?.release()
                            mediaPlayer = MediaPlayer().apply {
                                setDataSource(file.absolutePath)
                                prepare()
                                setOnCompletionListener {
                                    isPlayingAudio = false
                                    statusMessage = "Playback complete."
                                }
                                start()
                            }
                            isPlayingAudio = true
                        }.onFailure { err ->
                            statusMessage = "TTS Error: ${err.message}"
                            Toast.makeText(context, "TTS failed: ${err.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = !isGeneratingAudio,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
            ) {
                if (isGeneratingAudio) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synthesizing...", fontSize = 13.sp)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlayingAudio) "Replay Sample" else "🔊 Play Audio Sample", fontSize = 13.sp)
                }
            }

            Button(
                onClick = {
                    val updatedExt = card.extensions.copy(voiceId = selectedVoiceId)
                    onCardUpdated(card.copy(extensions = updatedExt))
                    Toast.makeText(context, "Set voice to $selectedVoiceId", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Assign Voice", fontSize = 13.sp)
            }
        }

        if (statusMessage.isNotBlank()) {
            Text(statusMessage, fontSize = 12.sp, color = Color(0xFF06B6D4))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Available Voice Models", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)

        if (isLoadingVoices) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFA855F7))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(voices) { voice ->
                    val isSelected = voice.id == selectedVoiceId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedVoiceId = voice.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF2B364B) else Color(0xFF151B26)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA855F7)) else null,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(voice.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                Text("ID: ${voice.id}", fontSize = 11.sp, color = Color.Gray)
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFA855F7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Context.cacheBufferDir(): File {
    val dir = File(cacheDir, "audio_samples")
    if (!dir.exists()) dir.mkdirs()
    return dir
}
