package ru.astrainteractive.soulkeeper.command.soul.command

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.LongArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.soulkeeper.command.soul.api.SoulsCommand
import ru.astrainteractive.soulkeeper.core.plugin.model.PluginPermission
import ru.astrainteractive.soulkeeper.data.dao.soul.model.SoulId

internal class SoulsListLiteralArgumentBuilder(
    private val multiplatformCommand: MultiplatformCommand,
    private val soulsCommandExecutor: SoulsCommandExecutor,
) {
    fun build(): LiteralArgumentBuilder<*> {
        return with(multiplatformCommand) {
            command("souls") {
                literal("page") {
                    argument(
                        "page",
                        IntegerArgumentType.integer(0)
                    ) { pageArg ->
                        runs { ctx ->
                            val page = ctx.requireArgument(pageArg)
                            soulsCommandExecutor.execute(
                                SoulsCommand.Intent.List(sender = ctx.getSender(), page = page)
                            )
                        }
                    }
                }
                literal("free") {
                    argument(
                        "soul_id",
                        LongArgumentType.longArg(0)
                    ) { idArg ->
                        runs { ctx ->
                            soulsCommandExecutor.execute(
                                SoulsCommand.Intent.Free(
                                    sender = ctx.getSender(),
                                    soulId = SoulId(ctx.requireArgument(idArg))
                                )
                            )
                        }
                    }
                }
                literal("teleport") {
                    argument(
                        "soul_id",
                        LongArgumentType.longArg(0)
                    ) { idArg ->
                        runs { ctx ->
                            ctx.requirePermission(PluginPermission.TeleportToSouls)
                            soulsCommandExecutor.execute(
                                SoulsCommand.Intent.TeleportToSoul(
                                    player = ctx.requirePlayer(),
                                    soulId = SoulId(ctx.requireArgument(idArg))
                                )
                            )
                        }
                    }
                }
                runs { ctx ->
                    soulsCommandExecutor.execute(SoulsCommand.Intent.List(sender = ctx.getSender(), page = 0))
                }
            }
        }
    }
}
