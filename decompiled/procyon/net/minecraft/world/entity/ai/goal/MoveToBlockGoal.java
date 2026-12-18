// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.Vec3i;
import net.minecraft.core.Position;
import net.minecraft.world.level.LevelReader;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;

public abstract class MoveToBlockGoal extends Goal
{
    private static final int GIVE_UP_TICKS = 1200;
    private static final int STAY_TICKS = 1200;
    private static final int INTERVAL_TICKS = 200;
    protected final PathfinderMob mob;
    public final double speedModifier;
    protected int nextStartTick;
    protected int tryTicks;
    private int maxStayTicks;
    protected BlockPos blockPos;
    private boolean reachedTarget;
    private final int searchRange;
    private final int verticalSearchRange;
    protected int verticalSearchStart;
    
    public MoveToBlockGoal(final PathfinderMob mob, final double speedModifier, final int searchRange) {
        this(mob, speedModifier, searchRange, 1);
    }
    
    @Override
    public void stop() {
        super.stop();
        this.blockPos = BlockPos.ZERO;
        this.mob.movingTarget = null;
    }
    
    public MoveToBlockGoal(final PathfinderMob mob, final double speedModifier, final int searchRange, final int verticalSearchRange) {
        this.blockPos = BlockPos.ZERO;
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.searchRange = searchRange;
        this.verticalSearchStart = 0;
        this.verticalSearchRange = verticalSearchRange;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }
    
    @Override
    public boolean canUse() {
        if (this.nextStartTick > 0) {
            --this.nextStartTick;
            return false;
        }
        this.nextStartTick = this.nextStartTick(this.mob);
        return this.findNearestBlock();
    }
    
    protected int nextStartTick(final PathfinderMob creature) {
        return Goal.reducedTickDelay(200 + creature.getRandom().nextInt(200));
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.tryTicks >= -this.maxStayTicks && this.tryTicks <= 1200 && this.isValidTarget(this.mob.level(), this.blockPos);
    }
    
    @Override
    public void start() {
        this.moveMobToBlock();
        this.tryTicks = 0;
        this.maxStayTicks = this.mob.getRandom().nextInt(this.mob.getRandom().nextInt(1200) + 1200) + 1200;
    }
    
    protected void moveMobToBlock() {
        this.mob.getNavigation().moveTo(this.blockPos.getX() + 0.5, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5, this.speedModifier);
    }
    
    public double acceptedDistance() {
        return 1.0;
    }
    
    protected BlockPos getMoveToTarget() {
        return this.blockPos.above();
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        final BlockPos moveToTarget = this.getMoveToTarget();
        if (!moveToTarget.closerToCenterThan(this.mob.position(), this.acceptedDistance())) {
            this.reachedTarget = false;
            ++this.tryTicks;
            if (this.shouldRecalculatePath()) {
                this.mob.getNavigation().moveTo(moveToTarget.getX() + 0.5, moveToTarget.getY(), moveToTarget.getZ() + 0.5, this.speedModifier);
            }
        }
        else {
            this.reachedTarget = true;
            --this.tryTicks;
        }
    }
    
    public boolean shouldRecalculatePath() {
        return this.tryTicks % 40 == 0;
    }
    
    protected boolean isReachedTarget() {
        return this.reachedTarget;
    }
    
    protected boolean findNearestBlock() {
        final int i = this.searchRange;
        final int i2 = this.verticalSearchRange;
        final BlockPos blockPos = this.mob.blockPosition();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i3 = this.verticalSearchStart; i3 <= i2; i3 = ((i3 > 0) ? (-i3) : (1 - i3))) {
            for (int i4 = 0; i4 < i; ++i4) {
                for (int i5 = 0; i5 <= i4; i5 = ((i5 > 0) ? (-i5) : (1 - i5))) {
                    for (int i6 = (i5 < i4 && i5 > -i4) ? i4 : 0; i6 <= i4; i6 = ((i6 > 0) ? (-i6) : (1 - i6))) {
                        mutableBlockPos.setWithOffset(blockPos, i5, i3 - 1, i6);
                        if (this.mob.isWithinHome(mutableBlockPos) && this.isValidTarget(this.mob.level(), mutableBlockPos)) {
                            this.blockPos = mutableBlockPos;
                            this.mob.movingTarget = ((mutableBlockPos == BlockPos.ZERO) ? null : mutableBlockPos.immutable());
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    
    protected abstract boolean isValidTarget(final LevelReader p0, final BlockPos p1);
}
