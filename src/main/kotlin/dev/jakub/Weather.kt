package dev.jakub

import dev.jakub.command.WeatherCommand
import dev.jakub.enums.WeatherTypes
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.MinecraftClient
import net.minecraft.client.network.ClientPlayerEntity
import net.minecraft.client.world.ClientWorld
import net.minecraft.text.Text
import net.minecraft.util.Formatting
import net.minecraft.world.biome.Biome
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class Weather : ModInitializer {

    companion object {
        const val MOD_ID = "weather"
        val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

        var showToast = true
        var showChatMessage = true
        var playSounds = true

        var weatherChanges = 0
        val weatherHistory = mutableListOf<WeatherTypes>()
    }

    private var lastWeather: WeatherTypes? = null
    private var tickCounter = 0

    override fun onInitialize() {
        LOGGER.info("Weather Notifier mod loaded! Stay informed about weather changes.")

        WeatherCommand.register()

        ClientTickEvents.START_CLIENT_TICK.register { client ->
            if (++tickCounter >= 20) {
                tickCounter = 0
                checkWeather(client)
            }
        }
    }

    private fun checkWeather(client: MinecraftClient) {
        val world = client.world
        val player = client.player
        if (world != null && player != null) {
            val currentWeather = detectWeather(world, player)

            if (lastWeather != currentWeather) {
                if (lastWeather != null) {
                    onWeatherChange(client, currentWeather)
                }
                lastWeather = currentWeather
            }
        }
    }

    private fun detectWeather(world: ClientWorld, player: ClientPlayerEntity): WeatherTypes {
        return when {
            world.isThundering -> WeatherTypes.THUNDER
            world.isRaining -> {
                if (world.getPrecipitation(player.blockPos) == Biome.Precipitation.SNOW) {
                    WeatherTypes.SNOW
                } else {
                    WeatherTypes.RAIN
                }
            }
            else -> WeatherTypes.CLEAR
        }
    }

    private fun onWeatherChange(client: MinecraftClient, weather: WeatherTypes) {
        // Update statistics
        weatherChanges++
        weatherHistory.add(weather)
        if (weatherHistory.size > 10) {
            weatherHistory.removeAt(0)
        }
        
        LOGGER.info("Weather changed to: $weather (Total changes: $weatherChanges)")

        if (showToast) {
            val toast = WeatherToast(client, weather)
            client.toastManager.add(toast)
        }

        if (showChatMessage && client.player != null) {
            val chatMessage = when (weather) {
                WeatherTypes.CLEAR -> Text.literal("☀ ").styled { it.withColor(Formatting.YELLOW) }
                    .append(Text.literal("The weather has cleared up!"))
                WeatherTypes.RAIN -> Text.literal("🌧 ").styled { it.withColor(Formatting.AQUA) }
                    .append(Text.literal("It's raining outside"))
                WeatherTypes.SNOW -> Text.literal("❄ ").styled { it.withColor(Formatting.WHITE) }
                    .append(Text.literal("Snow is falling"))
                WeatherTypes.THUNDER -> Text.literal("⚡ ").styled { it.withColor(Formatting.RED) }
                    .append(Text.literal("Thunderstorm warning!"))
            }
            client.player?.sendMessage(chatMessage, false)
        }
    }
}
