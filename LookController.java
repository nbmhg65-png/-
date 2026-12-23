package dev.mushroombot.humanize;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class LookController {
    private Vec3d lastPoint;
    private float jitterYaw;
    private float jitterPitch;

    /** Turns one step towards the point with easing and a small per-target error. */
    public void lookAt(ClientPlayerEntity player, Vec3d point, int maxSpeed) {
        if (!point.equals(lastPoint)) {
            lastPoint = point;
            jitterYaw = (float) HumanRandom.spread(1.0);
            jitterPitch = (float) HumanRandom.spread(1.0);
        }
        Vec3d d = point.subtract(player.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90f + jitterYaw;
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))) + jitterPitch;

        float dYaw = MathHelper.wrapDegrees(yaw - player.getYaw());
        float dPitch = pitch - player.getPitch();
        player.setYaw(player.getYaw() + step(dYaw, maxSpeed));
        player.setPitch(MathHelper.clamp(player.getPitch() + step(dPitch, maxSpeed), -90f, 90f));
    }

    private static float step(float diff, int maxSpeed) {
        float eased = MathHelper.clamp(diff * 0.45f, -maxSpeed, maxSpeed);
        if (Math.abs(eased) < 1f) eased = MathHelper.clamp(diff, -1f, 1f);
        return eased;
    }
}
