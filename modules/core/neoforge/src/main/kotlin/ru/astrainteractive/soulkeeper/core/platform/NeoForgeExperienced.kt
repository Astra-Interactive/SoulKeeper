package ru.astrainteractive.soulkeeper.core.platform

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astralibs.server.util.MinecraftUtil
import ru.astrainteractive.astralibs.server.util.getOnlinePlayer
import ru.astrainteractive.soulkeeper.core.platform.api.Experienced

@Suppress("ImplementationVisibility")
class NeoForgeExperienced(
    private val player: OnlineKPlayer
) : Experienced {
    override fun giveExperience(experience: Int) {
        MinecraftUtil.getOnlinePlayer(player.uuid)?.giveExperiencePoints(experience)
    }

    object OnlineMinecraftPlayerResolver : Experienced.Resolver<OnlineKPlayer> {
        override fun resolve(owner: OnlineKPlayer): Experienced {
            return NeoForgeExperienced(owner)
        }
    }
}
