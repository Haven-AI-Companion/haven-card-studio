package xyz.ssfdre38.haven.cardstudio.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.PointerIcon
import xyz.ssfdre38.haven.cardstudio.theme.*
import xyz.ssfdre38.haven.cardstudio.ui.CardStudioViewModel

@Composable
fun HavenTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 1,
    singleLine: Boolean = minLines == 1
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = HavenPurpleSecondary, fontSize = 13.sp) },
        placeholder = if (placeholder.isNotBlank()) { { Text(placeholder, color = Color.Gray) } } else null,
        minLines = minLines,
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = HavenSurfaceVariantDark,
            unfocusedContainerColor = HavenSurfaceVariantDark.copy(alpha = 0.85f),
            disabledContainerColor = HavenSurfaceVariantDark.copy(alpha = 0.50f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedTextColor = HavenTextPrimary,
            unfocusedTextColor = HavenTextPrimary,
            cursorColor = HavenPurplePrimary
        ),
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardEditorScreen(
    viewModel: CardStudioViewModel,
    serverUrl: String,
    token: String
) {
    val context = LocalContext.current
    val card by viewModel.cardState.collectAsState()
    val avatarBitmap by viewModel.avatarBitmap.collectAsState()
    val tokenCount by viewModel.tokenCount.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Basic Info", "Personality & Story", "Greetings", "Haven Spec", "Voice Studio", "Outfit Gallery", "Lorebook", "AI Studio")
    val focusRequester = remember { FocusRequester() }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.loadCardFromUri(context, it) }
    }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { stream ->
                    viewModel.exportPngCard(context, stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bitmap = android.graphics.BitmapFactory.decodeStream(stream)
                    if (bitmap != null) viewModel.setAvatarBitmap(bitmap)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(HavenDarkBackground)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && keyEvent.isCtrlPressed) {
                    when (keyEvent.key) {
                        Key.S -> {
                            saveLauncher.launch("${card.name.ifBlank { "character" }}.png")
                            true
                        }
                        Key.O -> {
                            filePickerLauncher.launch("*/*")
                            true
                        }
                        Key.One -> { selectedTab = 0; true }
                        Key.Two -> { selectedTab = 1; true }
                        Key.Three -> { selectedTab = 2; true }
                        Key.Four -> { selectedTab = 3; true }
                        Key.Five -> { selectedTab = 4; true }
                        Key.Six -> { selectedTab = 5; true }
                        Key.Seven -> { selectedTab = 6; true }
                        Key.Eight -> { selectedTab = 7; true }
                        else -> false
                    }
                } else false
            }
    ) {
        val isTablet = maxWidth >= 720.dp

        // Full-screen ambient background artwork with dark gradient overlay (Haven signature look)
        if (avatarBitmap != null) {
            Image(
                bitmap = avatarBitmap!!.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = 0.20f),
                contentScale = ContentScale.Crop
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header Bar (Translucent Glass)
            Surface(
                color = HavenSurfaceDark.copy(alpha = 0.90f),
                tonalElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = if (isTablet) 12.dp else 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Brush,
                            contentDescription = null,
                            tint = HavenPurplePrimary,
                            modifier = Modifier.size(if (isTablet) 28.dp else 22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isTablet) "Haven Card Studio v2.1.0" else "Card Studio v2.1.0",
                                color = HavenTextPrimary,
                                fontSize = if (isTablet) 18.sp else 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isTablet) {
                                Text(
                                    text = "Tablet Split-Pane Studio • Haven Theme",
                                    color = HavenPurpleSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = HavenSurfaceVariantDark.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark)
                        ) {
                            Text(
                                text = "~$tokenCount tokens",
                                color = HavenPurpleSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        if (isTablet) {
                            Button(
                                onClick = { filePickerLauncher.launch("*/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = HavenSurfaceVariantDark.copy(alpha = 0.85f), contentColor = HavenPurpleSecondary),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Card")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { saveLauncher.launch("${card.name.ifBlank { "character" }}.png") },
                                colors = ButtonDefaults.buttonColors(containerColor = HavenPurplePrimary, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save PNG")
                            }
                        } else {
                            IconButton(
                                onClick = { filePickerLauncher.launch("*/*") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = "Open", tint = HavenPurpleSecondary)
                            }
                            IconButton(
                                onClick = { saveLauncher.launch("${card.name.ifBlank { "character" }}.png") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save", tint = HavenPurplePrimary)
                            }
                        }
                    }
                }
            }

            if (isGenerating) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = HavenPurplePrimary,
                    trackColor = HavenSurfaceVariantDark
                )
            }

            if (isTablet) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        color = HavenSurfaceDark.copy(alpha = 0.82f),
                        modifier = Modifier
                            .width(340.dp)
                            .fillMaxHeight(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(180.dp)
                                    .clip(CircleShape)
                                    .background(HavenSurfaceVariantDark)
                                    .border(2.dp, HavenPurplePrimary, CircleShape)
                                    .clickable { imagePickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarBitmap != null) {
                                    Image(
                                        bitmap = avatarBitmap!!.asImageBitmap(),
                                        contentDescription = "Avatar Preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.AddAPhoto,
                                            contentDescription = null,
                                            tint = HavenPurpleSecondary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Tap to Pick Image", color = HavenTextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = card.name.ifBlank { "Unnamed Character" },
                                color = HavenTextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "By ${card.creator.ifBlank { "Unknown Author" }} • v${card.characterVersion}",
                                color = HavenTextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = HavenSurfaceVariantDark, contentColor = HavenTextPrimary),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Change Avatar Image")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.deployToHavenServer(serverUrl, token) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = HavenPurplePrimary, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Deploy to Haven")
                            }
                        }
                    }

                    VerticalDivider(color = HavenBorderDark)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        xyz.ssfdre38.haven.cardstudio.ui.tabs.CardHealthAuditor(card = card)
                        Spacer(modifier = Modifier.height(12.dp))

                        PrimaryScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = HavenSurfaceDark.copy(alpha = 0.88f),
                            contentColor = HavenPurplePrimary,
                            edgePadding = 8.dp
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = {
                                        Text(
                                            text = title,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedTab == index) HavenPurplePrimary else HavenTextSecondary
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            when (selectedTab) {
                                0 -> BasicInfoSection(card, avatarBitmap, viewModel) { imagePickerLauncher.launch("image/*") }
                                1 -> PersonalitySection(card, viewModel)
                                2 -> GreetingsSection(card, viewModel)
                                3 -> HavenSpecSection(card, viewModel)
                                4 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.VoiceSamplerTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } }, serverUrl = serverUrl, token = token)
                                5 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.OutfitGalleryTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } }, serverUrl = serverUrl, token = token)
                                6 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.WorldbookEditorTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } })
                                7 -> AiStudioSection(card, viewModel, serverUrl, token)
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    PrimaryScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = HavenSurfaceDark.copy(alpha = 0.88f),
                        contentColor = HavenPurplePrimary,
                        edgePadding = 8.dp
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedTab == index) HavenPurplePrimary else HavenTextSecondary
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = HavenSurfaceDark.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(HavenSurfaceVariantDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .border(1.dp, HavenBorderDark, RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(HavenSurfaceVariantDark)
                                        .border(2.dp, HavenPurplePrimary, CircleShape)
                                        .clickable { imagePickerLauncher.launch("image/*") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (avatarBitmap != null) {
                                        Image(
                                            bitmap = avatarBitmap!!.asImageBitmap(),
                                            contentDescription = "Avatar Preview",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = HavenPurpleSecondary, modifier = Modifier.size(24.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.name.ifBlank { "Unnamed Character" },
                                        color = HavenTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Tap circle to change face • v${card.characterVersion}",
                                        color = HavenPurpleSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            xyz.ssfdre38.haven.cardstudio.ui.tabs.CardHealthAuditor(card = card)
                            Spacer(modifier = Modifier.height(12.dp))

                            when (selectedTab) {
                                0 -> BasicInfoSection(card, avatarBitmap, viewModel) { imagePickerLauncher.launch("image/*") }
                                1 -> PersonalitySection(card, viewModel)
                                2 -> GreetingsSection(card, viewModel)
                                3 -> HavenSpecSection(card, viewModel)
                                4 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.VoiceSamplerTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } }, serverUrl = serverUrl, token = token)
                                5 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.OutfitGalleryTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } }, serverUrl = serverUrl, token = token)
                                6 -> xyz.ssfdre38.haven.cardstudio.ui.tabs.WorldbookEditorTab(card = card, onCardUpdated = { newCard -> viewModel.updateCard { newCard } })
                                7 -> AiStudioSection(card, viewModel, serverUrl, token)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BasicInfoSection(
    card: xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2,
    avatarBitmap: Bitmap?,
    viewModel: CardStudioViewModel,
    onPickImage: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Character Avatar & General Details", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(HavenSurfaceVariantDark)
                        .border(2.dp, HavenPurplePrimary, CircleShape)
                        .clickable { onPickImage() },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = HavenTextPrimary)
                            Text("Pick Image", color = HavenTextSecondary, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    HavenTextField(
                        value = card.name,
                        onValueChange = { newName -> viewModel.updateCard { it.copy(name = newName) } },
                        label = "Character Name",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HavenTextField(
                        value = card.creator,
                        onValueChange = { creator -> viewModel.updateCard { it.copy(creator = creator) } },
                        label = "Creator / Author",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HavenTextField(
                value = card.description,
                onValueChange = { desc -> viewModel.updateCard { it.copy(description = desc) } },
                label = "Description / Appearance",
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HavenTextField(
                value = card.creatorNotes,
                onValueChange = { notes -> viewModel.updateCard { it.copy(creatorNotes = notes) } },
                label = "Creator Notes / Instructions",
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Tags & Categories (${card.tags.size})", color = HavenTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))

            var tagInput by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                HavenTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    label = "Add Tag (e.g. Female, College, Roleplay)",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (tagInput.isNotBlank()) {
                            val currentTags = card.tags.toMutableList()
                            currentTags.add(tagInput.trim())
                            viewModel.updateCard { it.copy(tags = currentTags) }
                            tagInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add")
                }
            }

            if (card.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    card.tags.forEachIndexed { idx, tag ->
                        InputChip(
                            selected = true,
                            onClick = {
                                val currentTags = card.tags.toMutableList()
                                currentTags.removeAt(idx)
                                viewModel.updateCard { it.copy(tags = currentTags) }
                            },
                            label = { Text(tag, color = HavenTextPrimary, fontSize = 12.sp) },
                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(14.dp), tint = Color.Red) },
                            colors = InputChipDefaults.inputChipColors(containerColor = HavenSurfaceVariantDark)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalitySection(
    card: xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2,
    viewModel: CardStudioViewModel
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Personality & Roleplay System", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            HavenTextField(
                value = card.personality,
                onValueChange = { text -> viewModel.updateCard { it.copy(personality = text) } },
                label = "Personality Traits & Psychology",
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HavenTextField(
                value = card.scenario,
                onValueChange = { text -> viewModel.updateCard { it.copy(scenario = text) } },
                label = "Roleplay Scenario",
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HavenTextField(
                value = card.systemPrompt,
                onValueChange = { text -> viewModel.updateCard { it.copy(systemPrompt = text) } },
                label = "Custom System Prompt Override",
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
            HavenTextField(
                value = card.postHistoryInstructions,
                onValueChange = { text -> viewModel.updateCard { it.copy(postHistoryInstructions = text) } },
                label = "Post-History Instructions (Jailbreak / Style)",
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun GreetingsSection(
    card: xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2,
    viewModel: CardStudioViewModel
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Greetings & Example Dialogue", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))

            HavenTextField(
                value = card.firstMessage,
                onValueChange = { text -> viewModel.updateCard { it.copy(firstMessage = text) } },
                label = "Primary First Message",
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Alternate Greetings (${card.alternateGreetings.size})", color = HavenTextPrimary, fontWeight = FontWeight.SemiBold)
                Button(
                    onClick = {
                        val currentList = card.alternateGreetings.toMutableList()
                        currentList.add("New alternate scenario greeting...")
                        viewModel.updateCard { it.copy(alternateGreetings = currentList) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Greeting")
                }
            }

            card.alternateGreetings.forEachIndexed { idx, greeting ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HavenTextField(
                        value = greeting,
                        onValueChange = { updated ->
                            val currentList = card.alternateGreetings.toMutableList()
                            currentList[idx] = updated
                            viewModel.updateCard { it.copy(alternateGreetings = currentList) }
                        },
                        label = "Greeting #${idx + 1}",
                        minLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        val currentList = card.alternateGreetings.toMutableList()
                        currentList.removeAt(idx)
                        viewModel.updateCard { it.copy(alternateGreetings = currentList) }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFEF4444))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HavenTextField(
                value = card.messageExample,
                onValueChange = { text -> viewModel.updateCard { it.copy(messageExample = text) } },
                label = "Example Dialogue (<START> format)",
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HavenSpecSection(
    card: xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2,
    viewModel: CardStudioViewModel
) {
    val ext = card.extensions
    Card(
        colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Haven Engine Extensions & 3D Specs", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Specific attributes used for 3D VRM rendering and dynamic scene generation.", color = HavenTextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))

            HavenTextField(
                value = ext.outfit,
                onValueChange = { v -> viewModel.updateExtensions { it.copy(outfit = v) } },
                label = "Default Outfit",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            HavenTextField(
                value = ext.location,
                onValueChange = { v -> viewModel.updateExtensions { it.copy(location = v) } },
                label = "Default Location",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            HavenTextField(
                value = ext.mood,
                onValueChange = { v -> viewModel.updateExtensions { it.copy(mood = v) } },
                label = "Default Expression / Mood",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            HavenTextField(
                value = ext.clothingState,
                onValueChange = { v -> viewModel.updateExtensions { it.copy(clothingState = v) } },
                label = "Clothing State (dressed | semi-dressed | naked)",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            HavenTextField(
                value = ext.vrmModelPath,
                onValueChange = { v -> viewModel.updateExtensions { it.copy(vrmModelPath = v) } },
                label = "VRM 3D Model Path / URL",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AiStudioSection(
    card: xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2,
    viewModel: CardStudioViewModel,
    serverUrl: String,
    token: String
) {
    var conceptInput by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = HavenSurfaceDark.copy(alpha = 0.85f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, HavenBorderDark),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("AI Assist Studio (Powered by Haven Server)", color = HavenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Draft card fields or generate custom 2D portrait artwork using AI.", color = HavenTextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))

            HavenTextField(
                value = conceptInput,
                onValueChange = { conceptInput = it },
                label = "Enter character concept / theme",
                placeholder = "e.g. A competitive sci-fi pilot looking for a co-pilot",
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Draft Character Content:", color = HavenTextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.aiAssistGenerateField(serverUrl, token, "personality", conceptInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Draft Personality", fontSize = 12.sp)
                }
                Button(
                    onClick = { viewModel.aiAssistGenerateField(serverUrl, token, "scenario", conceptInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Draft Scenario", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.aiAssistGenerateField(serverUrl, token, "firstMessage", conceptInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Draft Opening", fontSize = 12.sp)
                }
                Button(
                    onClick = { viewModel.aiAssistGenerateField(serverUrl, token, "systemPrompt", conceptInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = HavenPurpleDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Draft SysPrompt", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = HavenBorderDark)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Generate 2D Portrait Artwork:", color = HavenTextPrimary, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.generateAvatarArtwork(serverUrl, token, conceptInput) },
                colors = ButtonDefaults.buttonColors(containerColor = HavenPurplePrimary, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Portrait Artwork")
            }
        }
    }
}
