@file:Suppress("KindImportDirection")

package ru.astrainteractive.soulkeeper.service.neoforge.soul

import net.minecraft.world.item.ItemStack
import ru.astrainteractive.astralibs.serialization.MinecraftItemStackSerializer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astralibs.server.util.MinecraftUtil
import ru.astrainteractive.astralibs.server.util.getOnlinePlayer
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.soulkeeper.core.platform.api.IsDeadPlayerProvider
import ru.astrainteractive.soulkeeper.data.dao.soul.model.StringFormatObject
import ru.astrainteractive.soulkeeper.service.api.soul.api.PlayerInventory
import ru.astrainteractive.soulkeeper.service.api.soul.model.AddItemsResult
import ru.astrainteractive.soulkeeper.service.neoforge.util.addItems

internal class NeoForgePlayerInventory(
    private val isDeadPlayerProvider: IsDeadPlayerProvider
) : PlayerInventory,
    Logger by JUtiltLogger("SoulKeeper-NeoForgePlayerInventory") {

    override fun canPickUpItems(player: OnlineKPlayer): Boolean {
        val serverPlayer = MinecraftUtil.getOnlinePlayer(player.uuid) ?: return false
        if (serverPlayer.abilities.instabuild) return false
        if (serverPlayer.gameMode.isCreative) return false
        return !isDeadPlayerProvider.isDead(player)
    }

    override fun addItems(player: OnlineKPlayer, items: List<StringFormatObject>): AddItemsResult {
        val itemStacks = items
            .map(StringFormatObject::raw)
            .map(MinecraftItemStackSerializer::decodeFromString)
            .mapNotNull { itemStackResult ->
                itemStackResult
                    .onFailure { t -> error(t) { "Failed to deserialize item stack" } }
                    .getOrNull()
            }
        val requestedAmount = itemStacks.sumOf(ItemStack::getCount)
        val leftovers = player.addItems(items = itemStacks, isDead = isDeadPlayerProvider::isDead)
        return AddItemsResult(
            leftovers = leftovers
                .mapNotNull { itemStack ->
                    MinecraftItemStackSerializer.encodeToString(itemStack)
                        .onFailure { t -> error(t) { "Failed to serialize leftover item stack" } }
                        .getOrNull()
                }
                .map(::StringFormatObject),
            isAnyItemAdded = leftovers.sumOf(ItemStack::getCount) < requestedAmount
        )
    }
}
