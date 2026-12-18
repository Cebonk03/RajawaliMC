// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.util.Mth;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Mob;

public final class LongJumpUtil
{
    public static Optional<Vec3> calculateJumpVectorForAngle(final Mob mob, final Vec3 target, final float maxJumpVelocity, final int angle, final boolean requireClearTransition) {
        final Vec3 vec3 = mob.position();
        final Vec3 vec4 = new Vec3(target.x - vec3.x, 0.0, target.z - vec3.z).normalize().scale(0.5);
        final Vec3 vec5 = target.subtract(vec4);
        final Vec3 vec6 = vec5.subtract(vec3);
        final float f = angle * 3.1415927f / 180.0f;
        final double atan2 = Math.atan2(vec6.z, vec6.x);
        final double d = vec6.subtract(0.0, vec6.y, 0.0).lengthSqr();
        final double squareRoot = Math.sqrt(d);
        final double d2 = vec6.y;
        final double gravity = mob.getGravity();
        final double sin = Math.sin(2.0f * f);
        final double d3 = Math.pow(Math.cos(f), 2.0);
        final double sin2 = Math.sin(f);
        final double cos = Math.cos(f);
        final double sin3 = Math.sin(atan2);
        final double cos2 = Math.cos(atan2);
        final double d4 = d * gravity / (squareRoot * sin - 2.0 * d2 * d3);
        if (d4 < 0.0) {
            return Optional.empty();
        }
        final double squareRoot2 = Math.sqrt(d4);
        if (squareRoot2 > maxJumpVelocity) {
            return Optional.empty();
        }
        final double d5 = squareRoot2 * cos;
        final double d6 = squareRoot2 * sin2;
        if (requireClearTransition) {
            final int i = Mth.ceil(squareRoot / d5) * 2;
            double d7 = 0.0;
            Vec3 vec7 = null;
            final EntityDimensions dimensions = mob.getDimensions(Pose.LONG_JUMPING);
            for (int i2 = 0; i2 < i - 1; ++i2) {
                d7 += squareRoot / i;
                final double d8 = sin2 / cos * d7 - Math.pow(d7, 2.0) * gravity / (2.0 * d4 * Math.pow(cos, 2.0));
                final double d9 = d7 * cos2;
                final double d10 = d7 * sin3;
                final Vec3 vec8 = new Vec3(vec3.x + d9, vec3.y + d8, vec3.z + d10);
                if (vec7 != null && !isClearTransition(mob, dimensions, vec7, vec8)) {
                    return Optional.empty();
                }
                vec7 = vec8;
            }
        }
        return Optional.of(new Vec3(d5 * cos2, d6, d5 * sin3).scale(0.949999988079071));
    }
    
    private static boolean isClearTransition(final Mob mob, final EntityDimensions dimensions, final Vec3 startPos, final Vec3 endPos) {
        final Vec3 vec3 = endPos.subtract(startPos);
        final double d = Math.min(dimensions.width(), dimensions.height());
        final int ceil = Mth.ceil(vec3.length() / d);
        final Vec3 vec4 = vec3.normalize();
        Vec3 vec5 = startPos;
        for (int i = 0; i < ceil; ++i) {
            vec5 = ((i == ceil - 1) ? endPos : vec5.add(vec4.scale(d * 0.8999999761581421)));
            if (!mob.level().noCollision(mob, dimensions.makeBoundingBox(vec5))) {
                return false;
            }
        }
        return true;
    }
}
