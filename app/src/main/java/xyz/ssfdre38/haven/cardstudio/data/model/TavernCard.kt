package xyz.ssfdre38.haven.cardstudio.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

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
data class HavenCardExtensions(
    val voiceId: String = "en_US-amy-medium",
    val outfit: String = "casual attire",
    val location: String = "cozy room",
    val mood: String = "smiling",
    @SerialName("clothing_state") val clothingState: String = "dressed",
    @SerialName("body_type") val bodyType: String = "",
    @SerialName("vrm_model_path") val vrmModelPath: String = ""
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
