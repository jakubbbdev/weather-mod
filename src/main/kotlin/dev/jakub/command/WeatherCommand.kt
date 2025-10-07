package dev.jakub.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.context.CommandContext
import dev.jakub.Weather
import dev.jakub.enums.WeatherTypes
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.text.Text
import net.minecraft.util.Formatting

object WeatherCommand {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommandManager.literal("weathermod")
                    .then(
                        ClientCommandManager.literal("stats")
                        .executes(::showStats))
                    .then(
                        ClientCommandManager.literal("toast")
                        .then(
                            ClientCommandManager.literal("on")
                            .executes { context -> toggleFeature(context, "toast", true) })
                        .then(
                            ClientCommandManager.literal("off")
                            .executes { context -> toggleFeature(context, "toast", false) }))
                    .then(
                        ClientCommandManager.literal("chat")
                        .then(
                            ClientCommandManager.literal("on")
                            .executes { context -> toggleFeature(context, "chat", true) })
                        .then(
                            ClientCommandManager.literal("off")
                            .executes { context -> toggleFeature(context, "chat", false) }))
                    .then(
                        ClientCommandManager.literal("sound")
                        .then(
                            ClientCommandManager.literal("on")
                            .executes { context -> toggleFeature(context, "sound", true) })
                        .then(
                            ClientCommandManager.literal("off")
                            .executes { context -> toggleFeature(context, "sound", false) }))
                    .then(
                        ClientCommandManager.literal("help")
                        .executes(::showHelp))
                    .executes(::showHelp)
            )
        }
    }

    private fun showStats(context: CommandContext<FabricClientCommandSource>): Int {
        val source = context.source
        source.sendFeedback(Text.literal("=== Weather Mod Statistics ===").styled { it.withColor(Formatting.GOLD).withBold(true) })
        source.sendFeedback(Text.literal("Total Weather Changes: ${Weather.Companion.weatherChanges}").styled { it.withColor(
            Formatting.YELLOW) })

        if (Weather.Companion.weatherHistory.isNotEmpty()) {
            source.sendFeedback(Text.literal("Recent Weather History:").styled { it.withColor(Formatting.AQUA) })
            Weather.Companion.weatherHistory.takeLast(5).forEachIndexed { index, weather ->
                val icon = when (weather) {
                    WeatherTypes.CLEAR -> "☀"
                    WeatherTypes.RAIN -> "🌧"
                    WeatherTypes.SNOW -> "❄"
                    WeatherTypes.THUNDER -> "⚡"
                }
                source.sendFeedback(Text.literal("  ${index + 1}. $icon ${weather.name}"))
            }
        }

        source.sendFeedback(Text.literal("\nFeature Status:").styled { it.withColor(Formatting.GREEN) })
        source.sendFeedback(Text.literal("  Toast: ${if (Weather.Companion.showToast) "✓ ON" else "✗ OFF"}"))
        source.sendFeedback(Text.literal("  Chat: ${if (Weather.Companion.showChatMessage) "✓ ON" else "✗ OFF"}"))
        source.sendFeedback(Text.literal("  Sound: ${if (Weather.Companion.playSounds) "✓ ON" else "✗ OFF"}"))

        return Command.SINGLE_SUCCESS
    }

    private fun toggleFeature(context: CommandContext<FabricClientCommandSource>, feature: String, enable: Boolean): Int {
        val source = context.source
        val status = if (enable) "enabled" else "disabled"

        when (feature) {
            "toast" -> {
                Weather.Companion.showToast = enable
                source.sendFeedback(Text.literal("Toast notifications $status").styled {
                    it.withColor(if (enable) Formatting.GREEN else Formatting.RED)
                })
            }
            "chat" -> {
                Weather.Companion.showChatMessage = enable
                source.sendFeedback(Text.literal("Chat messages $status").styled {
                    it.withColor(if (enable) Formatting.GREEN else Formatting.RED)
                })
            }
            "sound" -> {
                Weather.Companion.playSounds = enable
                source.sendFeedback(Text.literal("Sound effects $status").styled {
                    it.withColor(if (enable) Formatting.GREEN else Formatting.RED)
                })
            }
        }

        return Command.SINGLE_SUCCESS
    }

    private fun showHelp(context: CommandContext<FabricClientCommandSource>): Int {
        val source = context.source
        source.sendFeedback(Text.literal("=== Weather Mod Commands ===").styled { it.withColor(Formatting.GOLD).withBold(true) })
        source.sendFeedback(Text.literal("/weathermod stats").styled { it.withColor(Formatting.YELLOW) }
            .append(Text.literal(" - Show weather statistics")))
        source.sendFeedback(Text.literal("/weathermod toast on/off").styled { it.withColor(Formatting.YELLOW) }
            .append(Text.literal(" - Toggle toast notifications")))
        source.sendFeedback(Text.literal("/weathermod chat on/off").styled { it.withColor(Formatting.YELLOW) }
            .append(Text.literal(" - Toggle chat messages")))
        source.sendFeedback(Text.literal("/weathermod sound on/off").styled { it.withColor(Formatting.YELLOW) }
            .append(Text.literal(" - Toggle sound effects")))
        source.sendFeedback(Text.literal("/weathermod help").styled { it.withColor(Formatting.YELLOW) }
            .append(Text.literal(" - Show this help")))

        return Command.SINGLE_SUCCESS
    }
}