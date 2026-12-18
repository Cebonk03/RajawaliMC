// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class AirAndWaterRandomPos
{
    public static Vec3 getPos(final PathfinderMob mob, final int maxDistance, final int yRange, final int y, final double x, final double z, final double amplifier) {
        final boolean flag = GoalUtils.mobRestricted(mob, maxDistance);
        return RandomPos.generateRandomPos(mob, () -> generateRandomPos(mob, maxDistance, yRange, y, x, z, amplifier, flag));
    }
    
    public static BlockPos generateRandomPos(final PathfinderMob mob, final int maxDistance, final int yRange, final int y, final double x, final double z, final double amplifier, final boolean isRestricted) {
        final BlockPos blockPos = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), 0.0, maxDistance, yRange, y, x, z, amplifier);
        if (blockPos == null) {
            return null;
        }
        BlockPos blockPos2 = RandomPos.generateRandomPosTowardDirection(mob, maxDistance, mob.getRandom(), blockPos);
        if (!GoalUtils.isOutsideLimits(blockPos2, mob) && !GoalUtils.isRestricted(isRestricted, mob, blockPos2)) {
            blockPos2 = RandomPos.moveUpOutOfSolid(blockPos2, mob.level().getMaxY(), pos -> GoalUtils.isSolid(mob, pos));
            return GoalUtils.hasMalus(mob, blockPos2) ? null : blockPos2;
        }
        return null;
    }
}
