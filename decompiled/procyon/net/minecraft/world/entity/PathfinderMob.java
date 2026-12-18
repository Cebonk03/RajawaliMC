// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.Iterator;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

public abstract class PathfinderMob extends Mob
{
    protected static final float DEFAULT_WALK_TARGET_VALUE = 0.0f;
    public BlockPos movingTarget;
    
    protected PathfinderMob(final EntityType<? extends PathfinderMob> type, final Level level) {
        super(type, level);
    }
    
    public BlockPos getMovingTarget() {
        return this.movingTarget;
    }
    
    public float getWalkTargetValue(final BlockPos pos) {
        return this.getWalkTargetValue(pos, this.level());
    }
    
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    @Override
    public boolean checkSpawnRules(final LevelAccessor level, final EntitySpawnReason spawnReason) {
        return this.getWalkTargetValue(this.blockPosition(), level) >= 0.0f;
    }
    
    public boolean isPathFinding() {
        return !this.getNavigation().isDone();
    }
    
    public boolean isPanicking() {
        if (super.brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)) {
            return super.brain.getMemory(MemoryModuleType.IS_PANICKING).isPresent();
        }
        for (final WrappedGoal wrappedGoal : super.goalSelector.getAvailableGoals()) {
            if (wrappedGoal.isRunning() && wrappedGoal.getGoal() instanceof PanicGoal) {
                return true;
            }
        }
        return false;
    }
    
    protected boolean shouldStayCloseToLeashHolder() {
        return true;
    }
    
    @Override
    public void closeRangeLeashBehaviour(final Entity entity) {
        super.closeRangeLeashBehaviour(entity);
        if (this.shouldStayCloseToLeashHolder() && !this.isPanicking()) {
            super.goalSelector.enableControlFlag(Goal.Flag.MOVE);
            final float f = 2.0f;
            final float f2 = this.distanceTo(entity);
            final Vec3 vec3 = new Vec3(entity.getX() - this.getX(), entity.getY() - this.getY(), entity.getZ() - this.getZ()).normalize().scale(Math.max(f2 - 2.0f, 0.0f));
            this.getNavigation().moveTo(this.getX() + vec3.x, this.getY() + vec3.y, this.getZ() + vec3.z, this.followLeashSpeed());
        }
    }
    
    @Override
    public void whenLeashedTo(final Entity entity) {
        this.setHomeTo(entity.blockPosition(), (int)this.leashElasticDistance() - 1);
        super.whenLeashedTo(entity);
    }
    
    protected double followLeashSpeed() {
        return 1.0;
    }
}
