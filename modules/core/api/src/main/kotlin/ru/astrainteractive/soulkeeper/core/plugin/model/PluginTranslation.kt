@file:Suppress("LongParameterList")

package ru.astrainteractive.soulkeeper.core.plugin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.command.api.exception.CommandErrorMessages
import ru.astrainteractive.astralibs.command.api.reload.ReloadMessages
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocales
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration

@Serializable
data class PluginTranslation(
    @SerialName("command_error")
    val commandError: CommandError = CommandError(),
    @SerialName("reload")
    val reload: Reload = Reload(),
    @SerialName("soul_list")
    val soulList: SoulList = SoulList(),
    @SerialName("time_ago")
    val timeAgo: TimeAgo = TimeAgo(),
    @SerialName("soul")
    val soul: Soul = Soul()
) {
    @Serializable
    data class CommandError(
        @SerialName("no_permission")
        override val noPermission: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18У вас нет прав!")
                translation(MinecraftLocales.EN_US, "&#db2c18You don't have permission!")
            }
        ),
        @SerialName("wrong_usage")
        override val wrongUsage: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Команда введена неверно!")
                translation(MinecraftLocales.EN_US, "&#db2c18Wrong usage!")
            }
        ),
        @SerialName("players_only")
        override val playersOnly: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Эта команда только для игроков!")
                translation(MinecraftLocales.EN_US, "&#db2c18This command is for players only!")
            }
        ),
        @SerialName("player_not_found")
        override val playerNotFound: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Игрок не найден!")
                translation(MinecraftLocales.EN_US, "&#db2c18Player not found!")
            }
        ),
        @SerialName("invalid_argument")
        override val invalidArgument: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Неверное значение аргумента!")
                translation(MinecraftLocales.EN_US, "&#db2c18Invalid argument value!")
            }
        ),
        @SerialName("unknown_error")
        override val unknownError: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Команда не сработала: неизвестная ошибка")
                translation(MinecraftLocales.EN_US, "&#db2c18The command failed with an unknown error")
            }
        )
    ) : CommandErrorMessages

    @Serializable
    data class Reload(
        @SerialName("started")
        override val started: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Перезагружаю плагин")
                translation(MinecraftLocales.EN_US, "&#dbbb18Reloading the plugin")
            }
        ),
        @SerialName("completed")
        override val completed: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Плагин перезагружен")
                translation(MinecraftLocales.EN_US, "&#42f596Reload complete")
            }
        )
    ) : ReloadMessages

    @Serializable
    class SoulList(
        @SerialName("title")
        val title: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Души, которые вы видите:")
                translation(MinecraftLocales.EN_US, "&#42f596Souls you can see:")
            }
        ),
        @SerialName("empty_page")
        private val emptyPage: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18На странице %page% душ нет")
                translation(MinecraftLocales.EN_US, "&#db2c18No souls on page %page%")
            }
        ),
        @SerialName("entry")
        private val entry: LocalizedText = LocalizedText.shared(
            "&#b8b8b8%index%. &#d1a71d%owner% &#b8b8b8(%time_ago%) &#b8b8b8(%x%; %y%; %z%) %dist%m"
        ),
        @SerialName("free_button")
        val freeButton: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&#b50b05[ОСВОБОДИТЬ]")
            translation(MinecraftLocales.EN_US, "&#b50b05[FREE]")
        },
        @SerialName("teleport_button")
        val teleportButton: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&#1db2b8[ТП]")
            translation(MinecraftLocales.EN_US, "&#1db2b8[TP]")
        },
        @SerialName("next_page")
        val nextPage: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&#42f596[>>ДАЛЬШЕ>>]")
            translation(MinecraftLocales.EN_US, "&#42f596[>>NEXT>>]")
        },
        @SerialName("previous_page")
        val previousPage: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&#42f596[<<НАЗАД<<]")
            translation(MinecraftLocales.EN_US, "&#42f596[<<BACK<<]")
        }
    ) {
        fun emptyPage(page: Int): LocalizableComponent = emptyPage.replace("%page%", page.toString())

        fun entry(
            index: Int,
            owner: String,
            timeAgo: LocalizableComponent,
            distance: Int,
            x: Int,
            y: Int,
            z: Int
        ): LocalizableComponent {
            return entry.replaceAll(
                PlaceholderReplacement.plain("%index%", "$index"),
                PlaceholderReplacement.plain("%owner%", owner),
                PlaceholderReplacement.plain("%dist%", "$distance"),
                PlaceholderReplacement(placeholder = "%time_ago%", value = timeAgo),
                PlaceholderReplacement.plain("%x%", "$x"),
                PlaceholderReplacement.plain("%y%", "$y"),
                PlaceholderReplacement.plain("%z%", "$z")
            )
        }
    }

    @Serializable
    class TimeAgo(
        @SerialName("seconds")
        private val seconds: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%time% сек. назад")
            translation(MinecraftLocales.EN_US, "%time% seconds ago")
        },
        @SerialName("minutes")
        private val minutes: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%time% мин. назад")
            translation(MinecraftLocales.EN_US, "%time% minutes ago")
        },
        @SerialName("hours")
        private val hours: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%time% ч. назад")
            translation(MinecraftLocales.EN_US, "%time% hours ago")
        },
        @SerialName("days")
        private val days: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%time% дн. назад")
            translation(MinecraftLocales.EN_US, "%time% days ago")
        },
        @SerialName("months")
        private val months: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%time% мес. назад")
            translation(MinecraftLocales.EN_US, "%time% months ago")
        }
    ) {
        fun seconds(time: Duration): LocalizableComponent = seconds.replace("%time%", time.inWholeSeconds.toString())

        fun minutes(time: Duration): LocalizableComponent = minutes.replace("%time%", time.inWholeMinutes.toString())

        fun hours(time: Duration): LocalizableComponent = hours.replace("%time%", time.inWholeHours.toString())

        fun days(time: Duration): LocalizableComponent = days.replace("%time%", time.inWholeDays.toString())

        @Suppress("MagicNumber")
        fun months(time: Duration): LocalizableComponent = months.replace("%time%", time.inWholeDays.div(30).toString())
    }

    @Serializable
    class Soul(
        @SerialName("freed")
        val freed: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Душа теперь свободна!")
                translation(MinecraftLocales.EN_US, "&#42f596The soul is free now!")
            }
        ),
        @SerialName("free_failed")
        val freeFailed: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Не удалось освободить душу!")
                translation(MinecraftLocales.EN_US, "&#db2c18Could not free the soul!")
            }
        ),
        @SerialName("not_found")
        val notFound: LocalizedText = PREFIX.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Такой души нет!")
                translation(MinecraftLocales.EN_US, "&#db2c18Soul not found!")
            }
        ),
        @SerialName("name")
        private val name: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&#317dd4Душа игрока &#31d43c%player%")
            translation(MinecraftLocales.EN_US, "&#317dd4Soul of &#31d43c%player%")
        }
    ) {
        fun name(owner: String): LocalizableComponent = name.replace("%player%", owner)
    }

    companion object {
        private val PREFIX = LocalizedText.shared("&#18dbd1[SoulKeeper] ")
    }
}
