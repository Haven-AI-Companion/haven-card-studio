package xyz.ssfdre38.haven.cardstudio.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2

@Composable
fun CardHealthAuditor(card: TavernCardV2) {
    val firstMesWords = card.firstMessage.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
    val descWords = card.description.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
    val sysWords = card.systemPrompt.split("\\s+".toRegex()).filter { it.isNotBlank() }.size

    val estimatedTokens = (firstMesWords + descWords + sysWords) * 4 / 3

    val isOptimal = estimatedTokens in 150..2500
    val hasOutfit = card.extensions.outfit.isNotBlank()
    val hasVoice = card.extensions.voiceId.isNotBlank()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2638)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isOptimal) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isOptimal) Color(0xFF10B981) else Color(0xFFF59E0B),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isOptimal) "Card Health: Excellent" else "Card Health: Action Recommended",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "~$estimatedTokens Estimated Tokens (Greeting: $firstMesWords words | Desc: $descWords words)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text(if (hasVoice) "Voice Set" else "No Voice", fontSize = 10.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (hasVoice) Color(0xFF2B364B) else Color(0xFF374151),
                        labelColor = if (hasVoice) Color(0xFFA855F7) else Color.Gray
                    )
                )

                AssistChip(
                    onClick = {},
                    label = { Text(if (hasOutfit) "Outfit Set" else "No Outfit", fontSize = 10.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (hasOutfit) Color(0xFF2B364B) else Color(0xFF374151),
                        labelColor = if (hasOutfit) Color(0xFF06B6D4) else Color.Gray
                    )
                )
            }
        }
    }
}
