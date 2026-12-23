package dev.mushroombot.gui;

import dev.mushroombot.config.BotConfig;
import dev.mushroombot.core.BotController;
import dev.mushroombot.core.State;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public class ClickGuiScreen extends Screen {
    private static final int W = 220;
    private static final int H = 224;

    private final BotConfig config;
    private final BotController bot;

    public ClickGuiScreen(BotConfig config, BotController bot) {
        super(Text.literal("MushroomBot"));
        this.config = config;
        this.bot = bot;
    }

    @Override
    protected void init() {
        int x = (width - W) / 2 + 10;
        int y = (height - H) / 2 + 20;

        preset(x, y, "Медленно", 6, 14, 8);
        preset(x + 68, y, "Обычно", 2, 8, 12);
        preset(x + 136, y, "Быстро", 1, 3, 18);

        slider(x, y += 24, "Ломание: мин. пауза", "т", 1, 30, config.breakMin, v -> {
            config.breakMin = v;
        });
        slider(x, y += 22, "Ломание: макс. пауза", "т", 1, 40, config.breakMax, v -> {
            config.breakMax = v;
        });
        slider(x, y += 22, "Поворот камеры", "°/т", 4, 30, config.lookSpeed, v -> config.lookSpeed = v);
        slider(x, y += 22, "Пауза костной муки", "т", 2, 20, config.boneMealMin, v -> {
            config.boneMealMin = v;
            config.boneMealMax = v + 3;
        });
        slider(x, y += 22, "Между циклами: мин.", "с", 0, 10, config.cooldownMin, v -> config.cooldownMin = v);
        slider(x, y += 22, "Между циклами: макс.", "с", 0, 15, config.cooldownMax, v -> config.cooldownMax = v);

        addDrawableChild(ButtonWidget.builder(microText(), b -> {
            config.microPauses = !config.microPauses;
            b.setMessage(microText());
        }).dimensions(x, y += 22, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(bot.state() == State.IDLE ? "Старт" : "Стоп"), b -> {
                    close();
                    bot.toggle(client);
                }).dimensions(x, y += 22, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить точку"), b -> {
            if (bot.state() != State.IDLE) bot.stop(client, "точка сброшена");
            config.spot = null;
            config.stand = null;
        }).dimensions(x + 102, y, 98, 20).build());
    }

    private Text microText() {
        return Text.literal("Долгие паузы: " + (config.microPauses ? "вкл" : "выкл"));
    }

    private void preset(int x, int y, String name, int min, int max, int look) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> {
            config.breakMin = min;
            config.breakMax = max;
            config.lookSpeed = look;
            clearAndInit();
        }).dimensions(x, y, 64, 20).build());
    }

    private void slider(int x, int y, String label, String unit, int min, int max,
                        int current, IntConsumer setter) {
        double start = Math.max(0, Math.min(1, (current - min) / (double) (max - min)));
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.empty(), start) {
            {
                updateMessage();
            }

            private int current() {
                return min + (int) Math.round(value * (max - min));
            }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(label + ": " + current() + " " + unit));
            }

            @Override
            protected void applyValue() {
                setter.accept(current());
            }
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = (width - W) / 2;
        int top = (height - H) / 2;
        context.fill(left, top, left + W, top + H, 0xD0181818);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 7, 0xFFC89B6E);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
