package ru.astrainteractive.soulkeeper.service.bukkit.soul

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.soulkeeper.core.serialization.ItemStackSerializer
import ru.astrainteractive.soulkeeper.data.dao.soul.model.StringFormatObject
import ru.astrainteractive.soulkeeper.service.api.soul.api.PlayerInventory
import ru.astrainteractive.soulkeeper.service.api.soul.model.AddItemsResult

internal class BukkitPlayerInventory :
    PlayerInventory,
    Logger by JUtiltLogger("SoulKeeper-BukkitPlayerInventory") {

    override fun canPickUpItems(player: OnlineKPlayer): Boolean {
        return Bukkit.getPlayer(player.uuid) != null
    }

    override fun addItems(player: OnlineKPlayer, items: List<StringFormatObject>): AddItemsResult {
        val bukkitPlayer = Bukkit.getPlayer(player.uuid)
            ?: return AddItemsResult(leftovers = items, isAnyItemAdded = false)
        val itemStacks = items
            .map(StringFormatObject::raw)
            .map(ItemStackSerializer::decodeFromString)
            .mapNotNull { itemStackResult ->
                itemStackResult
                    .onFailure { t -> error(t) { "Failed to deserialize item stack" } }
                    .getOrNull()
            }
        val requestedAmount = itemStacks.sumOf(ItemStack::getAmount)

        @Suppress("SpreadOperator")
        val leftovers = bukkitPlayer.inventory.addItem(*itemStacks.toTypedArray()).values.toList()
        return AddItemsResult(
            leftovers = leftovers
                .mapNotNull { itemStack ->
                    ItemStackSerializer.encodeToString(itemStack)
                        .onFailure { t -> error(t) { "Failed to serialize leftover item stack" } }
                        .getOrNull()
                }
                .map(::StringFormatObject),
            isAnyItemAdded = leftovers.sumOf(ItemStack::getAmount) < requestedAmount
        )
    }
}
