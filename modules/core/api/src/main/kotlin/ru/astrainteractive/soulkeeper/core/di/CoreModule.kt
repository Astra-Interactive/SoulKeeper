package ru.astrainteractive.soulkeeper.core.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.StringFormat
import kotlinx.serialization.json.Json
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.coroutines.DefaultCoroutineScopes
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.compositeLifecycle
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.soulkeeper.core.platform.api.EffectEmitter
import ru.astrainteractive.soulkeeper.core.plugin.model.PluginTranslation
import ru.astrainteractive.soulkeeper.core.plugin.model.SoulsConfig
import java.io.File
import kotlin.time.Clock

class CoreModule(
    val dispatchers: KotlinDispatchers,
    val dataFolder: File,
    val effectEmitter: EffectEmitter,
    val multiplatformCommand: MultiplatformCommand
) : Logger by JUtiltLogger("CoreModule").withoutParentHandlers() {

    val clock: Clock = Clock.System

    private val coroutineScopes = DefaultCoroutineScopes(dispatchers = dispatchers, logger = this)
    val ioScope: CoroutineScope = coroutineScopes.ioScope
    val unconfinedScope: CoroutineScope = coroutineScopes.unconfinedScope
    val mainScope: CoroutineScope
        get() = coroutineScopes.mainScope

    val yamlFormat: StringFormat = YamlStringFormat.withPropertyPolymorphism()

    val translation = DefaultMutableKrate(
        factory = ::PluginTranslation,
        loader = {
            yamlFormat.parseOrWriteIntoDefault(
                file = dataFolder.resolve("translations.yml"),
                logger = this,
                default = ::PluginTranslation
            )
        }
    ).asCachedKrate()

    val soulsConfigKrate = DefaultMutableKrate(
        factory = ::SoulsConfig,
        loader = {
            yamlFormat.parseOrWriteIntoDefault(
                file = dataFolder.resolve("souls_config.yml"),
                logger = this,
                default = ::SoulsConfig
            )
        }
    ).asCachedKrate()

    val jsonStringFormat: StringFormat = Json {
        isLenient = true
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    val lifecycle: Lifecycle = compositeLifecycle(
        coroutineScopes,
        Lifecycle.Lambda(
            onReload = {
                soulsConfigKrate.getValue()
                translation.getValue()
            }
        ),
        logger = this
    )
}
