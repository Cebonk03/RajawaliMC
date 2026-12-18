// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class AirRandomPos
{
    public static Vec3 getPosTowards(final PathfinderMob mob, final int radius, final int yRange, final int y, final Vec3 vectorPosition, final double amplifier) {
        final Vec3 vec3 = vectorPosition.subtract(mob.getX(), mob.getY(), mob.getZ());
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = AirAndWaterRandomPos.generateRandomPos(mob, radius, yRange, y, vec3.x, vec3.z, amplifier, flag);
            return (blockPos != null && !GoalUtils.isWater(mob, blockPos)) ? blockPos : null;
        });
    }
}
