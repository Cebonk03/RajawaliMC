// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class WaterAvoidingRandomFlyingGoal extends WaterAvoidingRandomStrollGoal
{
    public WaterAvoidingRandomFlyingGoal(final PathfinderMob mob, final double speedModifier) {
        super(mob, speedModifier);
    }
    
    @Override
    protected Vec3 getPosition() {
        final Vec3 viewVector = super.mob.getViewVector(0.0f);
        final int i = 8;
        final Vec3 pos = HoverRandomPos.getPos(super.mob, 8, 7, viewVector.x, viewVector.z, 1.5707964f, 3, 1);
        return (pos != null) ? pos : AirAndWaterRandomPos.getPos(super.mob, 8, 4, -2, viewVector.x, viewVector.z, 1.5707963705062866);
    }
}
