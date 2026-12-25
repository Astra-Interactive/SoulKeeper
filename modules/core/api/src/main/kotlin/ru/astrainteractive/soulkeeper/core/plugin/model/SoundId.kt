package ru.astrainteractive.soulkeeper.core.plugin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class SoundId(
    @SerialName("value")
    val value: String
)
