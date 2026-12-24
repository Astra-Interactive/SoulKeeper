package ru.astrainteractive.soulkeeper.core.platform

import org.bukkit.Bukkit
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.soulkeeper.core.platform.api.Experienced

@Suppress("ImplementationVisibility")
class BukkitExperienced(
    private val player: OnlineKPlayer
) : Experienced {
    override fun giveExperience(experience: Int) {
        Bukkit.getPlayer(player.uuid)?.giveExp(experience)
    }

    object OnlineMinecraftPlayerResolver : Experienced.Resolver<OnlineKPlayer> {
        override fun resolve(owner: OnlineKPlayer): Experienced {
            return BukkitExperienced(owner)
        }
    }
}
