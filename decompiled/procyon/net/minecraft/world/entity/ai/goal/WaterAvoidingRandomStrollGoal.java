// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.PathfinderMob;

public class WaterAvoidingRandomStrollGoal extends RandomStrollGoal
{
    public static final float PROBABILITY = 0.001f;
    protected final float probability;
    
    public WaterAvoidingRandomStrollGoal(final PathfinderMob mob, final double speedModifier) {
        this(mob, speedModifier, 0.001f);
    }
    
    public WaterAvoidingRandomStrollGoal(final PathfinderMob mob, final double speedModifier, final float probability) {
        super(mob, speedModifier);
        this.probability = probability;
    }
    
    @Override
    protected Vec3 getPosition() {
        if (super.mob.isInWater()) {
            final Vec3 pos = LandRandomPos.getPos(super.mob, 15, 7);
            return (pos == null) ? super.getPosition() : pos;
        }
        return (super.mob.getRandom().nextFloat() >= this.probability) ? LandRandomPos.getPos(super.mob, 10, 7) : super.getPosition();
    }
}
