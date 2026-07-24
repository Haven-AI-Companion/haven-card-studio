package xyz.ssfdre38.haven.cardstudio.ui.tabs

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import xyz.ssfdre38.haven.cardstudio.data.model.OutfitItem
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import xyz.ssfdre38.haven.cardstudio.data.network.HavenApiClient
import xyz.ssfdre38.haven.cardstudio.ui.screens.HavenTextField

@Composable
fun OutfitGalleryTab(
    card: TavernCardV2,
    onCardUpdated: (TavernCardV2) -> Unit,
    serverUrl: String,
    token: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var outfits by remember { mutableStateOf(card.extensions.outfits.ifEmpty {
        listOf(
            OutfitItem(name = "Casual Outfit", description = "casual attire", location = "cozy room", clothingState = "dressed"),
            OutfitItem(name = "Formal Outfit", description = "elegant formal dress", location = "grand hall", clothingState = "dressed"),
            OutfitItem(name = "Sleepwear", description = "soft silk pyjamas", location = "bedroom", clothingState = "dressed")
        )
    }) }

    var showAddDialog by remember { mutableStateOf(false) }
    var newOutfitName by remember { mutableStateOf("") }
    var newOutfitDesc by remember { mutableStateOf("") }
    var newOutfitLoc by remember { mutableStateOf("") }
    var generatingOutfitId by remember { mutableStateOf<String?>(null) }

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
                    imageVector = Icons.Default.Checkroom,
                    contentDescription = null,
                    tint = Color(0xFF06B6D4),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Multi-Outfit Gallery Studio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Manage & generate SD portraits for multiple outfit states",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Outfit", fontSize = 12.sp)
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(outfits) { outfit ->
                val isGenerating = generatingOutfitId == outfit.id
                val isActiveOutfit = card.extensions.outfit.equals(outfit.description, ignoreCase = true)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActiveOutfit) Color(0xFF1E2638) else Color(0xFF151B26)
                    ),
                    border = if (isActiveOutfit) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF06B6D4)) else null,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Portrait Image or Placeholder
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0B0E14))
                                .border(1.dp, Color(0xFF2B364B), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!outfit.portraitUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = outfit.portraitUrl,
                                    contentDescription = outfit.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Default.Checkroom, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                            }
                        }

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(outfit.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                if (isActiveOutfit) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("(Active Card Outfit)", fontSize = 10.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                                }
                            }
                            Text("Outfit: ${outfit.description}", fontSize = 12.sp, color = Color.LightGray)
                            if (outfit.location.isNotBlank()) {
                                Text("Location: ${outfit.location}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        // Action Buttons
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        generatingOutfitId = outfit.id
                                        val prompt = "masterpiece, highly detailed portrait of ${card.name}, wearing ${outfit.description}, in ${outfit.location.ifBlank { "indoor environment" }}"
                                        val res = HavenApiClient.generateAvatarArtwork(serverUrl, token, prompt)
                                        generatingOutfitId = null

                                        res.onSuccess { url ->
                                            val updatedList = outfits.map { item ->
                                                if (item.id == outfit.id) item.copy(portraitUrl = url) else item
                                            }
                                            outfits = updatedList
                                            val updatedExt = card.extensions.copy(outfits = updatedList)
                                            onCardUpdated(card.copy(extensions = updatedExt))
                                            Toast.makeText(context, "Generated portrait for ${outfit.name}", Toast.LENGTH_SHORT).show()
                                        }.onFailure { err ->
                                            Toast.makeText(context, "SD Gen Failed: ${err.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                enabled = !isGenerating,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Gen Art", fontSize = 11.sp)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        val updatedExt = card.extensions.copy(
                                            outfit = outfit.description,
                                            location = outfit.location,
                                            outfits = outfits
                                        )
                                        onCardUpdated(card.copy(extensions = updatedExt))
                                        Toast.makeText(context, "Set active outfit to ${outfit.name}", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Active", tint = Color(0xFF10B981))
                                }

                                IconButton(
                                    onClick = {
                                        outfits = outfits.filterNot { it.id == outfit.id }
                                        val updatedExt = card.extensions.copy(outfits = outfits)
                                        onCardUpdated(card.copy(extensions = updatedExt))
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Outfit State", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HavenTextField(value = newOutfitName, onValueChange = { newOutfitName = it }, label = "Outfit Name (e.g. Beachwear)")
                    HavenTextField(value = newOutfitDesc, onValueChange = { newOutfitDesc = it }, label = "Description (e.g. red bikini)")
                    HavenTextField(value = newOutfitLoc, onValueChange = { newOutfitLoc = it }, label = "Location (e.g. tropical beach)")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newOutfitName.isNotBlank() && newOutfitDesc.isNotBlank()) {
                            val newItem = OutfitItem(name = newOutfitName, description = newOutfitDesc, location = newOutfitLoc)
                            outfits = outfits + newItem
                            val updatedExt = card.extensions.copy(outfits = outfits)
                            onCardUpdated(card.copy(extensions = updatedExt))
                            newOutfitName = ""
                            newOutfitDesc = ""
                            newOutfitLoc = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF151B26)
        )
    }
}
