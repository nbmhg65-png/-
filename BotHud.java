package dev.mushroombot.hud;

import dev.mushroombot.core.BotController;
import dev.mushroombot.core.State;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class BotHud implements HudElement {
    private final BotController bot;

    public BotHud(BotController bot) {
        this.bot = bot;
    }

    @Override
    public void render(DrawContext context, RenderTickCounter tickCounter) {
        if (bot.state() == State.IDLE) return;
        String[] lines = {
                "MushroomBot: " + bot.state(),
                "Цикл: " + bot.stats.cycle,
                "Выращено: " + bot.stats.grown,
                "Срублено блоков: " + bot.stats.mined,
                "Земли восстановлено: " + bot.stats.dirtRestored
        };
        for (int i = 0; i < lines.length; i++) {
            context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                    lines[i], 4, 4 + i * 10, 0xFFFFFFFF);
        }
    }
}
