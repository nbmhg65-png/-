package dev.mushroombot;

import dev.mushroombot.config.BotConfig;
import dev.mushroombot.core.BotController;
import dev.mushroombot.gui.ClickGuiScreen;
import dev.mushroombot.hud.BotHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MushroomBotClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BotConfig config = BotConfig.load();
        BotController bot = new BotController(config);

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("mushroombot", "main"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mushroombot.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        KeyBinding gui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mushroombot.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.wasPressed()) bot.toggle(mc);
            while (gui.wasPressed()) mc.setScreen(new ClickGuiScreen(config, bot));
            bot.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("mushroombot", "hud"), new BotHud(bot));
    }
}
