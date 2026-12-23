package dev.mushroombot.core;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SpotFinder {
    private SpotFinder() {}

    /** Returns {dirt, stand} for the nearest usable spot, or null. */
    public static BlockPos[] find(MinecraftClient mc) {
        BlockPos origin = mc.player.getBlockPos();
        BlockPos[] best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate(origin.add(-6, -2, -6), origin.add(6, 0, 6))) {
            double dist = p.getSquaredDistance(origin);
            if (dist >= bestDist || !usable(mc, p)) continue;
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos stand = p.offset(d, 2).up();
                if (mc.world.getBlockState(stand.down()).isSolidBlock(mc.world, stand.down())
                        && mc.world.getBlockState(stand).isAir()
                        && mc.world.getBlockState(stand.up()).isAir()) {
                    best = new BlockPos[]{p.toImmutable(), stand.toImmutable()};
                    bestDist = dist;
                    break;
                }
            }
        }
        return best;
    }

    private static boolean usable(MinecraftClient mc, BlockPos p) {
        if (!mc.world.getBlockState(p).isOf(Blocks.DIRT)) return false;
        if (!mc.world.getBlockState(p.down()).isSolidBlock(mc.world, p.down())) return false;
        for (int i = 1; i <= 7; i++) {
            if (!mc.world.getBlockState(p.up(i)).isAir()) return false;
        }
        return true;
    }
}
