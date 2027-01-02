package ru.astrainteractive.soulkeeper.core.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astralibs.serialization.BukkitItemStackSerializer

object ItemStackSerializer : KSerializer<ItemStack> {
    private const val LEGACY_KEY = "item_stack"

    override val descriptor: SerialDescriptor = BukkitItemStackSerializer.descriptor

    fun encodeToString(itemStack: ItemStack): Result<String> {
        return BukkitItemStackSerializer.encodeToString(itemStack)
    }

    fun decodeFromString(string: String): Result<ItemStack> {
        return BukkitItemStackSerializer.decodeFromString(string).recoverCatching {
            val configuration = YamlConfiguration()
            configuration.loadFromString(string)
            configuration.getItemStack(LEGACY_KEY)
                ?: error("Could not get item stack from string: $string")
        }
    }

    override fun serialize(encoder: Encoder, value: ItemStack) {
        BukkitItemStackSerializer.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): ItemStack {
        return decodeFromString(decoder.decodeString()).getOrElse { t ->
            throw SerializationException(t.message ?: "Could not decode Bukkit ItemStack", t)
        }
    }
}
