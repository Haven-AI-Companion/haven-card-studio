package xyz.ssfdre38.haven.cardstudio.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.ssfdre38.haven.cardstudio.data.model.CharacterBook
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import xyz.ssfdre38.haven.cardstudio.data.model.WorldbookEntry
import xyz.ssfdre38.haven.cardstudio.ui.screens.HavenTextField

@Composable
fun WorldbookEditorTab(
    card: TavernCardV2,
    onCardUpdated: (TavernCardV2) -> Unit
) {
    var entries by remember { mutableStateOf(card.extensions.characterBook.entries) }
    var bookName by remember { mutableStateOf(card.extensions.characterBook.name.ifBlank { "${card.name} Lorebook" }) }

    var showAddDialog by remember { mutableStateOf(false) }
    var newKeys by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }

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
                    imageVector = Icons.Default.Book,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Worldbook & Lorebook Editor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Keyword-triggered world lore stored in character_book chunk",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Entry", fontSize = 12.sp)
            }
        }

        HavenTextField(
            value = bookName,
            onValueChange = {
                bookName = it
                val updatedBook = card.extensions.characterBook.copy(name = it, entries = entries)
                onCardUpdated(card.copy(extensions = card.extensions.copy(characterBook = updatedBook)))
            },
            label = "Lorebook Title",
            modifier = Modifier.fillMaxWidth()
        )

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF151B26), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No Lorebook Entries Yet", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Click 'Add Entry' to attach keyword lore to this card", color = Color.DarkGray, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(entries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF151B26)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Keywords: ${entry.keys.joinToString(", ")}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                                IconButton(
                                    onClick = {
                                        entries = entries.filterNot { it.id == entry.id }
                                        val updatedBook = CharacterBook(name = bookName, entries = entries)
                                        onCardUpdated(card.copy(extensions = card.extensions.copy(characterBook = updatedBook)))
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = entry.content, fontSize = 12.sp, color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Lorebook Entry", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HavenTextField(value = newKeys, onValueChange = { newKeys = it }, label = "Trigger Keywords (comma separated, e.g. room,dorm)")
                    HavenTextField(value = newContent, onValueChange = { newContent = it }, label = "Lore Content", singleLine = false)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newKeys.isNotBlank() && newContent.isNotBlank()) {
                            val keysList = newKeys.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            val newEntry = WorldbookEntry(keys = keysList, content = newContent)
                            entries = entries + newEntry
                            val updatedBook = CharacterBook(name = bookName, entries = entries)
                            onCardUpdated(card.copy(extensions = card.extensions.copy(characterBook = updatedBook)))
                            newKeys = ""
                            newContent = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Add Entry")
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
