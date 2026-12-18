// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class RandomSwimmingGoal extends RandomStrollGoal
{
    public RandomSwimmingGoal(final PathfinderMob mob, final double speedModifier, final int interval) {
        super(mob, speedModifier, interval);
    }
    
    @Override
    protected Vec3 getPosition() {
        return BehaviorUtils.getRandomSwimmablePos(super.mob, 10, 7);
    }
}
