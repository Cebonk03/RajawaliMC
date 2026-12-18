// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class HoverRandomPos
{
    public static Vec3 getPos(final PathfinderMob mob, final int radius, final int yRange, final double x, final double z, final float amplifier, final int maxSwimUp, final int minSwimUp) {
        final boolean flag = GoalUtils.mobRestricted(mob, radius);
        return RandomPos.generateRandomPos(mob, () -> {
            final BlockPos blockPos = RandomPos.generateRandomDirectionWithinRadians(mob.getRandom(), 0.0, radius, yRange, 0, x, z, amplifier);
            if (blockPos == null) {
                return null;
            }
            else {
                final BlockPos blockPos2 = LandRandomPos.generateRandomPosTowardDirection(mob, radius, flag, blockPos);
                if (blockPos2 == null) {
                    return null;
                }
                else {
                    final BlockPos blockPos3 = RandomPos.moveUpToAboveSolid(blockPos2, mob.getRandom().nextInt(maxSwimUp - minSwimUp + 1) + minSwimUp, mob.level().getMaxY(), pos -> GoalUtils.isSolid(mob, pos));
                    return (!GoalUtils.isWater(mob, blockPos3) && !GoalUtils.hasMalus(mob, blockPos3)) ? blockPos3 : null;
                }
            }
        });
    }
}
