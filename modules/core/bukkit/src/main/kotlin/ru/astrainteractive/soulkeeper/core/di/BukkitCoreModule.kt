package ru.astrainteractive.soulkeeper.core.di

import org.bstats.bukkit.Metrics
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin

class BukkitCoreModule(val plugin: LifecyclePlugin) {

    val eventListener = EventListener.Default()

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            eventListener.onEnable(plugin)
            @Suppress("MagicNumber")
            Metrics(plugin, 23714)
        },
        onDisable = {
            eventListener.onDisable()
        }
    )
}
