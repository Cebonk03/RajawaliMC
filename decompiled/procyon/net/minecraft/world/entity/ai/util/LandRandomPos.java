// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import java.util.function.ToDoubleFunction;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class LandRandomPos
{
    public static Vec3 getPos(final PathfinderMob mob, final int radius, final int verticalRange) {
        Objects.requireNonNull(mob);
        return getPos(mob, radius, verticalRange, mob::getWalkTargetValue);
    }
    
    public static Vec3 getPos(final PathfinderMob mob, final int radius, final int yRange, final ToDoubleFunction<BlockPos> toDoubleFunction) {
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(() -> {
            final BlockPos blockPos = RandomPos.generateRandomDirection(mob.getRandom(), radius, yRange);
            final BlockPos blockPos2 = generateRandomPosTowardDirection(mob, radius, flag, blockPos);
            return (blockPos2 == null) ? null : movePosUpOutOfSolid(mob, blockPos2);
        }, toDoubleFunction);
    }
    
    public static Vec3 getPosTowards(final PathfinderMob mob, final int radius, final int yRange, final Vec3 vectorPosition) {
        final Vec3 vec3 = vectorPosition.subtract(mob.getX(), mob.getY(), mob.getZ());
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return getPosInDirection(mob, 0.0, radius, yRange, vec3, flag);
    }
    
    public static Vec3 getPosAway(final PathfinderMob mob, final int radius, final int yRange, final Vec3 vectorPosition) {
        return getPosAway(mob, 0.0, radius, yRange, vectorPosition);
    }
    
    public static Vec3 getPosAway(final PathfinderMob mob, final double minDistance, final double maxDistance, final int yRange, final Vec3 vectorPosition) {
        Vec3 vec3 = mob.position().subtract(vectorPosition);
        if (vec3.length() == 0.0) {
            vec3 = new Vec3(mob.getRandom().nextDouble() - 0.5, 0.0, mob.getRandom().nextDouble() - 0.5);
        }
        final boolean flag = GoalUtils.mobRestricted(mob, maxDistance);
        return getPosInDirection(mob, minDistance, maxDistance, yRange, vec3, flag);
    }
    
    private static Vec3 getPosInDirection(final PathfinderMob mob, final double minDistance, final double maxDistance, final int yRange, final Vec3 vectorPosition, final boolean isRestricted) {
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), minDistance, maxDistance, yRange, 0, vectorPosition.x, vectorPosition.z, 1.5707963705062866);
            if (blockPos == null) {
                return null;
            }
            else {
                final BlockPos blockPos2 = generateRandomPosTowardDirection(mob, maxDistance, isRestricted, blockPos);
                return (blockPos2 == null) ? null : movePosUpOutOfSolid(mob, blockPos2);
            }
        });
    }
    
    public static BlockPos movePosUpOutOfSolid(final PathfinderMob mob, BlockPos pos) {
        pos = RandomPos.moveUpOutOfSolid(pos, mob.level().getMaxY(), pos1 -> GoalUtils.isSolid(mob, pos1));
        return (!GoalUtils.isWater(mob, pos) && !GoalUtils.hasMalus(mob, pos)) ? pos : null;
    }
    
    public static BlockPos generateRandomPosTowardDirection(final PathfinderMob mob, final double radius, final boolean isRestricted, final BlockPos pos) {
        final BlockPos blockPos = RandomPos.generateRandomPosTowardDirection(mob, radius, mob.getRandom(), pos);
        return (!GoalUtils.isOutsideLimits(blockPos, mob) && !GoalUtils.isRestricted(isRestricted, mob, blockPos) && !GoalUtils.isNotStable(mob.getNavigation(), blockPos)) ? blockPos : null;
    }
}
