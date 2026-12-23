package dev.mushroombot.core;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public final class MushroomScanner {
    private MushroomScanner() {}

    /** Stem blocks above the planting position, bottom first. */
    public static List<BlockPos> stem(MinecraftClient mc, BlockPos base) {
        List<BlockPos> out = new ArrayList<>();
        for (int y = 0; y <= 13; y++) add(mc, out, base.up(y), Blocks.MUSHROOM_STEM);
        return out;
    }

    public static List<BlockPos> cap(MinecraftClient mc, BlockPos base) {
        List<BlockPos> out = new ArrayList<>();
        for (int y = 0; y <= 14; y++)
            for (int x = -3; x <= 3; x++)
                for (int z = -3; z <= 3; z++)
                    add(mc, out, base.add(x, y, z), Blocks.BROWN_MUSHROOM_BLOCK);
        return out;
    }

    private static void add(MinecraftClient mc, List<BlockPos> out, BlockPos p, Block block) {
        if (mc.world.getBlockState(p).isOf(block)) out.add(p);
    }
}
