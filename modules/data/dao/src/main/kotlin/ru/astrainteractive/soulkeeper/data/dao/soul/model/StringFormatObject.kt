package ru.astrainteractive.soulkeeper.data.dao.soul.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StringFormatObject(
    @SerialName("raw")
    val raw: String
)
