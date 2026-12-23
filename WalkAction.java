package dev.mushroombot.action;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class WalkAction {
    private WalkAction() {}

    /** Presses WASD relative to the current view. Returns true on arrival. */
    public static boolean moveTo(MinecraftClient mc, double x, double z, double tolerance) {
        release(mc);
        double dx = x - mc.player.getX();
        double dz = z - mc.player.getZ();
        if (Math.hypot(dx, dz) <= tolerance) return true;

        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float diff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        mc.options.forwardKey.setPressed(Math.abs(diff) < 67.5f);
        mc.options.backKey.setPressed(Math.abs(diff) > 112.5f);
        mc.options.rightKey.setPressed(diff > 22.5f && diff < 157.5f);
        mc.options.leftKey.setPressed(diff < -22.5f && diff > -157.5f);
        mc.options.jumpKey.setPressed(mc.player.horizontalCollision && mc.player.isOnGround());
        return false;
    }

    public static void release(MinecraftClient mc) {
        mc.options.forwardKey.setPressed(false);
        mc.options.backKey.setPressed(false);
        mc.options.leftKey.setPressed(false);
        mc.options.rightKey.setPressed(false);
        mc.options.jumpKey.setPressed(false);
    }
}
