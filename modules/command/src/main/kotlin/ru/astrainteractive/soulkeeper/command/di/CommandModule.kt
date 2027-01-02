package ru.astrainteractive.soulkeeper.command.di

import ru.astrainteractive.astralibs.command.api.exception.DefaultCommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.command.api.reload.reloadCommand
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.soulkeeper.command.soul.command.SoulsCommandExecutor
import ru.astrainteractive.soulkeeper.command.soul.command.SoulsListLiteralArgumentBuilder
import ru.astrainteractive.soulkeeper.command.soulkrate.command.SoulKrateLiteralArgumentBuilder
import ru.astrainteractive.soulkeeper.core.di.CoreModule
import ru.astrainteractive.soulkeeper.core.plugin.model.PluginPermission
import ru.astrainteractive.soulkeeper.data.dao.soul.api.SoulRepository
import ru.astrainteractive.soulkeeper.service.api.di.SoulsModule

class CommandModule(
    coreModule: CoreModule,
    soulRepository: SoulRepository,
    soulsModule: SoulsModule,
    commandRegistrarContext: CommandRegistrarContext,
    lifecyclePlugin: Lifecycle
) {
    private val commandExceptionHandler = DefaultCommandExceptionHandler(
        multiplatformCommand = coreModule.multiplatformCommand,
        messagesProvider = { coreModule.translation.cachedValue.commandError },
        logger = JUtiltLogger("SoulKeeper-CommandExceptionHandler")
    )

    private val multiplatformCommand = coreModule.multiplatformCommand
        .withFailureHandler(commandExceptionHandler::onFailure)

    private val nodes = listOf(
        SoulsListLiteralArgumentBuilder(
            multiplatformCommand = multiplatformCommand,
            soulsCommandExecutor = SoulsCommandExecutor(
                ioScope = coreModule.ioScope,
                soulRepository = soulRepository,
                clock = coreModule.clock,
                translationKrate = coreModule.translation,
                dispatchers = coreModule.dispatchers,
            ),
        ).build(),
        SoulKrateLiteralArgumentBuilder(
            multiplatformCommand = multiplatformCommand,
            stringFormat = coreModule.yamlFormat,
            dataFolder = coreModule.dataFolder,
            ioScope = coreModule.ioScope,
            playerInventory = soulsModule.playerInventory,
            translationKrate = coreModule.translation,
        ).build(),
        multiplatformCommand.reloadCommand(
            alias = "skreload",
            permission = PluginPermission.Reload,
            lifecycle = lifecyclePlugin,
            messagesProvider = { coreModule.translation.cachedValue.reload }
        )
    )

    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            commandRegistrarContext.registerWhenReady(nodes, coreModule.unconfinedScope)
        }
    )
}
