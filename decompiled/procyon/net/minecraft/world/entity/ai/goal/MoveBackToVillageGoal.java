// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.core.SectionPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;

public class MoveBackToVillageGoal extends RandomStrollGoal
{
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    
    public MoveBackToVillageGoal(final PathfinderMob mob, final double speedModifier, final boolean checkNoActionTime) {
        super(mob, speedModifier, 10, checkNoActionTime);
    }
    
    @Override
    public boolean canUse() {
        final ServerLevel serverLevel = (ServerLevel)super.mob.level();
        final BlockPos blockPos = super.mob.blockPosition();
        return !serverLevel.isVillage(blockPos) && super.canUse();
    }
    
    @Override
    protected Vec3 getPosition() {
        final ServerLevel serverLevel = (ServerLevel)super.mob.level();
        final BlockPos blockPos = super.mob.blockPosition();
        final SectionPos sectionPos = SectionPos.of(blockPos);
        final SectionPos sectionPos2 = BehaviorUtils.findSectionClosestToVillage(serverLevel, sectionPos, 2);
        return (sectionPos2 != sectionPos) ? DefaultRandomPos.getPosTowards(super.mob, 10, 7, Vec3.atBottomCenterOf(sectionPos2.center()), 1.5707963705062866) : null;
    }
}
