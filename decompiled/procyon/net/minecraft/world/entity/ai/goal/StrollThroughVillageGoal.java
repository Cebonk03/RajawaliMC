// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;

public class StrollThroughVillageGoal extends Goal
{
    private static final int DISTANCE_THRESHOLD = 10;
    private final PathfinderMob mob;
    private final int interval;
    private BlockPos wantedPos;
    
    public StrollThroughVillageGoal(final PathfinderMob mob, final int interval) {
        this.mob = mob;
        this.interval = Goal.reducedTickDelay(interval);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        if (this.mob.hasControllingPassenger()) {
            return false;
        }
        if (this.mob.level().isBrightOutside()) {
            return false;
        }
        if (this.mob.getRandom().nextInt(this.interval) != 0) {
            return false;
        }
        final ServerLevel serverLevel = (ServerLevel)this.mob.level();
        final BlockPos blockPos = this.mob.blockPosition();
        if (!serverLevel.isCloseToVillage(blockPos, 6)) {
            return false;
        }
        final Vec3 pos = LandRandomPos.getPos(this.mob, 15, 7, pos1 -> -serverLevel.sectionsToVillage(SectionPos.of(pos1)));
        this.wantedPos = ((pos == null) ? null : BlockPos.containing(pos));
        return this.wantedPos != null;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.wantedPos != null && !this.mob.getNavigation().isDone() && this.mob.getNavigation().getTargetPos().equals(this.wantedPos);
    }
    
    @Override
    public void tick() {
        if (this.wantedPos != null) {
            final PathNavigation navigation = this.mob.getNavigation();
            if (navigation.isDone() && !this.wantedPos.closerToCenterThan(this.mob.position(), 10.0)) {
                Vec3 vec3 = Vec3.atBottomCenterOf(this.wantedPos);
                final Vec3 vec4 = this.mob.position();
                final Vec3 vec5 = vec4.subtract(vec3);
                vec3 = vec5.scale(0.4).add(vec3);
                final Vec3 vec6 = vec3.subtract(vec4).normalize().scale(10.0).add(vec4);
                BlockPos blockPos = BlockPos.containing(vec6);
                blockPos = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos);
                if (!navigation.moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0)) {
                    this.moveRandomly();
                }
            }
        }
    }
    
    private void moveRandomly() {
        final RandomSource random = this.mob.getRandom();
        final BlockPos heightmapPos = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.mob.blockPosition().offset(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
        this.mob.getNavigation().moveTo(heightmapPos.getX(), heightmapPos.getY(), heightmapPos.getZ(), 1.0);
    }
}
