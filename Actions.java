package dev.mushroombot.action;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.function.Predicate;

public final class Actions {
    private Actions() {}

    public static int findHotbar(MinecraftClient mc, Predicate<ItemStack> filter) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && filter.test(stack)) return i;
        }
        return -1;
    }

    public static boolean select(MinecraftClient mc, Predicate<ItemStack> filter) {
        int slot = findHotbar(mc, filter);
        if (slot < 0) return false;
        mc.player.getInventory().setSelectedSlot(slot);
        return true;
    }

    /** What the crosshair actually points at right now, or null. */
    public static BlockHitResult crosshair(MinecraftClient mc) {
        HitResult hit = mc.player.raycast(mc.player.getBlockInteractionRange(), 1.0f, false);
        return hit instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? b : null;
    }

    /** True if the point on the target block is reachable and not hidden. */
    public static boolean canSee(MinecraftClient mc, BlockPos pos, Vec3d point) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d dir = point.subtract(eye);
        if (dir.length() > mc.player.getBlockInteractionRange() - 0.1) return false;
        Vec3d end = point.add(dir.normalize().multiply(0.05));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, end,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }

    /** A visible point on a block face (or inner point), or null. */
    public static Vec3d visiblePoint(MinecraftClient mc, BlockPos pos) {
        Vec3d center = Vec3d.ofCenter(pos);
        if (canSee(mc, pos, center)) return center;
        for (Direction d : Direction.values()) {
            Vec3d p = center.add(d.getOffsetX() * 0.45, d.getOffsetY() * 0.45, d.getOffsetZ() * 0.45);
            if (canSee(mc, pos, p)) return p;
        }
        return null;
    }

    public static void use(MinecraftClient mc, BlockHitResult hit) {
        if (mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    /** Vanilla left click. Only used on blocks the held axe breaks instantly. */
    public static void hit(MinecraftClient mc, BlockPos pos, Direction side) {
        mc.interactionManager.attackBlock(pos, side);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
