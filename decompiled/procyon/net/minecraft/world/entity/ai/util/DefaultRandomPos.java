// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class DefaultRandomPos
{
    public static Vec3 getPos(final PathfinderMob mob, final int radius, final int verticalDistance) {
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = RandomPos.generateRandomDirection(mob.getRandom(), radius, verticalDistance);
            return generateRandomPosTowardDirection(mob, radius, flag, blockPos);
        });
    }
    
    public static Vec3 getPosTowards(final PathfinderMob mob, final int radius, final int yRange, final Vec3 targetPos, final double amplifier) {
        final Vec3 vec3 = targetPos.subtract(mob.getX(), mob.getY(), mob.getZ());
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), 0.0, radius, yRange, 0, vec3.x, vec3.z, amplifier);
            return (blockPos == null) ? null : generateRandomPosTowardDirection(mob, radius, flag, blockPos);
        });
    }
    
    public static Vec3 getPosAway(final PathfinderMob mob, final int radius, final int yRange, final Vec3 avoidPos) {
        final Vec3 vec3 = mob.position().subtract(avoidPos);
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), 0.0, radius, yRange, 0, vec3.x, vec3.z, 1.5707963705062866);
            return (blockPos == null) ? null : generateRandomPosTowardDirection(mob, radius, flag, blockPos);
        });
    }
    
    private static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final int radius, final boolean isRestricted, final BlockPos pos) {
        final BlockPos blockPos = RandomPos.generateRandomPosTowardDirection(mob, radius, mob.getRandom(), pos);
        return (!GoalUtils.isOutsideLimits(blockPos, mob) && !GoalUtils.isRestricted(isRestricted, mob, blockPos) && !GoalUtils.isNotStable(mob.getNavigation(), blockPos) && !GoalUtils.hasMalus(mob, blockPos)) ? blockPos : null;
    }
}
