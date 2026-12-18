// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.tags.FluidTags;
import java.util.EnumSet;
import net.minecraft.world.entity.Mob;

public class FloatGoal extends Goal
{
    private final Mob mob;
    
    public FloatGoal(final Mob mob) {
        this.mob = mob;
        if (mob.level().paperConfig().entities.behavior.spawnerNerfedMobsShouldJump) {
            mob.goalFloat = this;
        }
        this.setFlags(EnumSet.of(Flag.JUMP));
        mob.getNavigation().setCanFloat(true);
    }
    
    @Override
    public boolean canUse() {
        return (this.mob.isInWater() && this.mob.getFluidHeight(FluidTags.WATER) > this.mob.getFluidJumpThreshold()) || this.mob.isInLava();
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        if (this.mob.getRandom().nextFloat() < 0.8f) {
            this.mob.getJumpControl().jump();
        }
    }
}
