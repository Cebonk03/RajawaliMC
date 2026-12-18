// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.dolphin.Dolphin;

public class DolphinJumpGoal extends JumpGoal
{
    private static final int[] STEPS_TO_CHECK;
    private final Dolphin dolphin;
    private final int interval;
    private boolean breached;
    
    public DolphinJumpGoal(final Dolphin dolphin, final int interval) {
        this.dolphin = dolphin;
        this.interval = Goal.reducedTickDelay(interval);
    }
    
    @Override
    public boolean canUse() {
        if (this.dolphin.getRandom().nextInt(this.interval) != 0) {
            return false;
        }
        final Direction motionDirection = this.dolphin.getMotionDirection();
        final int stepX = motionDirection.getStepX();
        final int stepZ = motionDirection.getStepZ();
        final BlockPos blockPos = this.dolphin.blockPosition();
        for (final int i : DolphinJumpGoal.STEPS_TO_CHECK) {
            if (!this.waterIsClear(blockPos, stepX, stepZ, i) || !this.surfaceIsClear(blockPos, stepX, stepZ, i)) {
                return false;
            }
        }
        return true;
    }
    
    private boolean waterIsClear(final BlockPos pos, final int dx, final int dz, final int scale) {
        final BlockPos blockPos = pos.offset(dx * scale, 0, dz * scale);
        return this.dolphin.level().getFluidState(blockPos).is(FluidTags.WATER) && !this.dolphin.level().getBlockState(blockPos).blocksMotion();
    }
    
    private boolean surfaceIsClear(final BlockPos pos, final int dx, final int dz, final int scale) {
        return this.dolphin.level().getBlockState(pos.offset(dx * scale, 1, dz * scale)).isAir() && this.dolphin.level().getBlockState(pos.offset(dx * scale, 2, dz * scale)).isAir();
    }
    
    @Override
    public boolean canContinueToUse() {
        final double d = this.dolphin.getDeltaMovement().y;
        return (d * d >= 0.029999999329447746 || this.dolphin.getXRot() == 0.0f || Math.abs(this.dolphin.getXRot()) >= 10.0f || !this.dolphin.isInWater()) && !this.dolphin.onGround();
    }
    
    @Override
    public boolean isInterruptable() {
        return false;
    }
    
    @Override
    public void start() {
        final Direction motionDirection = this.dolphin.getMotionDirection();
        this.dolphin.setDeltaMovement(this.dolphin.getDeltaMovement().add(motionDirection.getStepX() * 0.6, 0.7, motionDirection.getStepZ() * 0.6));
        this.dolphin.getNavigation().stop();
    }
    
    @Override
    public void stop() {
        this.dolphin.setXRot(0.0f);
    }
    
    @Override
    public void tick() {
        final boolean flag = this.breached;
        if (!flag) {
            final FluidState fluidState = this.dolphin.level().getFluidState(this.dolphin.blockPosition());
            this.breached = fluidState.is(FluidTags.WATER);
        }
        if (this.breached && !flag) {
            this.dolphin.playSound(SoundEvents.DOLPHIN_JUMP, 1.0f, 1.0f);
        }
        final Vec3 deltaMovement = this.dolphin.getDeltaMovement();
        if (deltaMovement.y * deltaMovement.y < 0.029999999329447746 && this.dolphin.getXRot() != 0.0f) {
            this.dolphin.setXRot(Mth.rotLerp(0.2f, this.dolphin.getXRot(), 0.0f));
        }
        else if (deltaMovement.length() > 9.999999747378752E-6) {
            final double d = deltaMovement.horizontalDistance();
            final double d2 = Math.atan2(-deltaMovement.y, d) * 180.0 / 3.1415927410125732;
            this.dolphin.setXRot((float)d2);
        }
    }
    
    static {
        STEPS_TO_CHECK = new int[] { 0, 1, 4, 5, 6, 7 };
    }
}
