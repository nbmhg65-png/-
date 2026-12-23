package dev.mushroombot.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BotConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mushroombot.json");

    // Pause between broken blocks, in ticks (20 ticks = 1 s)
    public int breakMin = 2;
    public int breakMax = 8;
    public int boneMealMin = 4;
    public int boneMealMax = 7;
    public int lookSpeed = 12;      // max degrees per tick
    public int cooldownMin = 2;     // seconds
    public int cooldownMax = 5;
    public boolean microPauses = true;

    // Remembered dirt block and standing block (BlockPos.asLong)
    public Long spot;
    public Long stand;

    public static BotConfig load() {
        if (Files.exists(FILE)) {
            try {
                BotConfig c = GSON.fromJson(Files.readString(FILE), BotConfig.class);
                if (c != null) return c;
            } catch (IOException | RuntimeException e) {
                System.err.println("[mushroombot] Bad config, using defaults: " + e.getMessage());
            }
        }
        return new BotConfig();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[mushroombot] Cannot save config: " + e.getMessage());
        }
    }
}
