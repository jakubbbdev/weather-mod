package dev.jakub

import dev.jakub.enums.WeatherTypes
import net.minecraft.client.MinecraftClient
import net.minecraft.client.font.TextRenderer
import net.minecraft.client.gl.RenderPipelines
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.toast.Toast
import net.minecraft.client.toast.ToastManager
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.sound.SoundEvents
import net.minecraft.text.Text
import net.minecraft.util.Identifier

class WeatherToast(private val client: MinecraftClient, private val weather: WeatherTypes) : Toast {
    private val title: Text
    private val message: Text
    private val iconItem: ItemStack
    private var visibility: Toast.Visibility = Toast.Visibility.SHOW
    private var soundPlayed = false

    companion object {
        private val TEXTURE = Identifier.ofVanilla("toast/advancement")
        private val TYPE = Any()

        private val MESSAGES = mapOf(
            WeatherTypes.CLEAR to listOf(
                "The sun is shining!",
                "Clear skies ahead",
                "Perfect weather outside",
                "The storm has passed"
            ),
            WeatherTypes.RAIN to listOf(
                "It's starting to rain",
                "Grab an umbrella!",
                "Rainy weather incoming",
                "The clouds are crying"
            ),
            WeatherTypes.SNOW to listOf(
                "It's starting to snow",
                "Winter wonderland!",
                "Snowflakes falling",
                "Cold and snowy"
            ),
            WeatherTypes.THUNDER to listOf(
                "Thunderstorm incoming!",
                "Lightning strikes!",
                "Dangerous weather ahead",
                "Thunder and lightning!"
            )
        )
    }

    init {
        this.title = when (weather) {
            WeatherTypes.CLEAR -> Text.literal("☀ Weather Alert").styled { it.withColor(0xFFFF00) }
            WeatherTypes.RAIN -> Text.literal("🌧 Weather Alert").styled { it.withColor(0x5599FF) }
            WeatherTypes.SNOW -> Text.literal("❄ Weather Alert").styled { it.withColor(0xFFFFFF) }
            WeatherTypes.THUNDER -> Text.literal("⚡ Weather Alert").styled { it.withColor(0xFF5555) }
        }

        val messages = MESSAGES[weather] ?: listOf("Weather changed")
        this.message = Text.literal(messages.random())

        this.iconItem = when (weather) {
            WeatherTypes.CLEAR -> ItemStack(Items.SUNFLOWER)
            WeatherTypes.RAIN -> ItemStack(Items.WATER_BUCKET)
            WeatherTypes.SNOW -> ItemStack(Items.SNOWBALL)
            WeatherTypes.THUNDER -> ItemStack(Items.LIGHTNING_ROD)
        }

        playSound()
    }

    override fun draw(context: DrawContext, textRenderer: TextRenderer, startTime: Long) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, width, height)

        context.drawItem(iconItem, 8, 8)

        context.drawText(textRenderer, title, 30, 7, -1, true)
        context.drawText(textRenderer, message, 30, 18, -256, true)
    }
    
    private fun playSound() {
        if (!Weather.playSounds) return
        val player = client.player ?: return
        
        when (weather) {
            WeatherTypes.CLEAR -> player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f)
            WeatherTypes.RAIN -> player.playSound(SoundEvents.WEATHER_RAIN, 0.5f, 1.0f)
            WeatherTypes.SNOW -> player.playSound(SoundEvents.BLOCK_SNOW_PLACE, 0.8f, 1.0f)
            WeatherTypes.THUNDER -> player.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.6f, 1.0f)
        }
    }

    override fun getVisibility(): Toast.Visibility = visibility

    override fun update(manager: ToastManager, time: Long) {
        visibility = if (time >= 5000L * manager.notificationDisplayTimeMultiplier) {
            Toast.Visibility.HIDE
        } else {
            Toast.Visibility.SHOW
        }
    }

    override fun getType(): Any = TYPE

    override fun getWidth(): Int = 160

    override fun getHeight(): Int = 32
}

