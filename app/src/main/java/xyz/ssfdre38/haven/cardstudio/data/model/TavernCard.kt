package xyz.ssfdre38.haven.cardstudio.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KokoroVoice(
    val id: String = "af_sarah",
    val name: String = "Sarah (Female, Kokoro)",
    val type: String = "kokoro"
)

@Serializable
data class WorldbookEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val keys: List<String> = emptyList(),
    val content: String = "",
    val enabled: Boolean = true,
    @SerialName("insertion_order") val insertionOrder: Int = 10,
    val selective: Boolean = false
)

@Serializable
data class CharacterBook(
    val name: String = "",
    val entries: List<WorldbookEntry> = emptyList()
)

@Serializable
data class OutfitItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "Default Casual",
    val description: String = "casual attire",
    val location: String = "cozy room",
    @SerialName("clothing_state") val clothingState: String = "dressed",
    @SerialName("portrait_url") val portraitUrl: String? = null
)

@Serializable
data class HavenCardExtensions(
    val voiceId: String = "af_sarah",
    val outfit: String = "casual attire",
    val location: String = "cozy room",
    val mood: String = "smiling",
    @SerialName("clothing_state") val clothingState: String = "dressed",
    @SerialName("body_type") val bodyType: String = "",
    @SerialName("vrm_model_path") val vrmModelPath: String = "",
    val outfits: List<OutfitItem> = emptyList(),
    @SerialName("character_book") val characterBook: CharacterBook = CharacterBook()
)

@Serializable
data class TavernCardV2(
    val name: String = "",
    val description: String = "",
    val personality: String = "",
    val scenario: String = "",
    @SerialName("first_mes") val firstMessage: String = "",
    @SerialName("alternate_greetings") val alternateGreetings: List<String> = emptyList(),
    @SerialName("mes_example") val messageExample: String = "",
    @SerialName("creator_notes") val creatorNotes: String = "",
    @SerialName("system_prompt") val systemPrompt: String = "",
    @SerialName("post_history_instructions") val postHistoryInstructions: String = "",
    val tags: List<String> = emptyList(),
    val creator: String = "",
    @SerialName("character_version") val characterVersion: String = "1.0.0",
    val extensions: HavenCardExtensions = HavenCardExtensions()
)

@Serializable
data class TavernCardContainer(
    val spec: String = "chara_card_v2",
    @SerialName("spec_version") val specVersion: String = "2.0",
    val data: TavernCardV2 = TavernCardV2()
)

data class LocalCardProject(
    val id: String,
    val card: TavernCardV2,
    val imagePath: String? = null,
    val lastModified: Long = System.currentTimeMillis()
)
