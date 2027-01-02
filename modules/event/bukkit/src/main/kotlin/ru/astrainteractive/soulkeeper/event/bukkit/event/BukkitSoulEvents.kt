package ru.astrainteractive.soulkeeper.event.bukkit.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.StringFormat
import org.bukkit.World
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.server.location.KLocation
import ru.astrainteractive.astralibs.server.util.asKLocation
import ru.astrainteractive.astralibs.server.util.asOnlineMinecraftPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.soulkeeper.core.platform.api.EffectEmitter
import ru.astrainteractive.soulkeeper.core.plugin.model.SoulsConfig
import ru.astrainteractive.soulkeeper.core.serialization.ItemStackSerializer
import ru.astrainteractive.soulkeeper.data.dao.soul.api.SoulRepository
import ru.astrainteractive.soulkeeper.data.dao.soul.krate.PlayerSoulKrate
import ru.astrainteractive.soulkeeper.data.dao.soul.model.DefaultSoul
import ru.astrainteractive.soulkeeper.data.dao.soul.model.StringFormatObject
import java.io.File
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal class BukkitSoulEvents(
    private val soulRepository: SoulRepository,
    private val clock: Clock,
    private val ioScope: CoroutineScope,
    private val dataFolder: File,
    private val stringFormat: StringFormat,
    soulsConfigKrate: CachedKrate<SoulsConfig>,
    private val effectEmitter: EffectEmitter,
) : EventListener, Logger by JUtiltLogger("SoulKeeper-BukkitSoulEvents") {
    private val soulsConfig by soulsConfigKrate

    private fun resolveSoulLocation(event: PlayerDeathEvent): KLocation {
        return when {
            event.player.location.world.environment == World.Environment.THE_END -> {
                val endLocation = event.player.location.clone()
                if (endLocation.y < soulsConfig.endLocationLimitY) {
                    endLocation.y = soulsConfig.endLocationLimitY
                }
                endLocation
            }

            else -> event.player.location
        }.asKLocation()
    }

    private fun encodeDrops(event: PlayerDeathEvent): List<StringFormatObject> {
        val failedDrops = mutableListOf<ItemStack>()
        val encoded = buildList {
            event.drops.forEach { itemStack ->
                ItemStackSerializer.encodeToString(itemStack)
                    .onSuccess { raw -> add(StringFormatObject(raw)) }
                    .onFailure { t ->
                        error(t) { "Failed to serialize item stack" }
                        failedDrops.add(itemStack)
                    }
            }
        }
        event.drops.clear()
        event.drops.addAll(failedDrops)
        return encoded
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun playerDeathEvent(event: PlayerDeathEvent) {
        val soulItems = when {
            event.keepInventory -> emptyList()
            else -> encodeDrops(event)
        }
        val soulExp = when {
            event.keepLevel -> 0

            else -> {
                val exp = event.droppedExp.times(soulsConfig.retainedXp).toInt()
                event.droppedExp = 0
                exp
            }
        }

        if (soulItems.isEmpty() && soulExp <= 0) return

        val soul = DefaultSoul(
            exp = soulExp,
            ownerUUID = event.player.uniqueId,
            ownerLastName = event.player.name,
            createdAt = clock.now(),
            isFree = soulsConfig.soulFreeAfter == 0.seconds,
            location = resolveSoulLocation(event),
            items = soulItems,
        )
        ioScope.launch {
            PlayerSoulKrate(
                stringFormat = stringFormat,
                dataFolder = dataFolder,
                createdAt = soul.createdAt,
                ownerUUID = soul.ownerUUID,
            ).save(soul)
        }
        ioScope.launch { soulRepository.insertSoul(soul) }
        info { "#playerDeathEvent soul: $soul" }
        val player = event.player.asOnlineMinecraftPlayer()
        effectEmitter.spawnParticleForPlayer(
            location = soul.location,
            player = player,
            config = soulsConfig.particles.soulCreated
        )
        effectEmitter.playSoundForPlayer(
            location = soul.location,
            player = player,
            sound = soulsConfig.sounds.soulDropped
        )
    }
}
