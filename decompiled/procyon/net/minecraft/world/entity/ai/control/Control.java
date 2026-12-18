// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;

public interface Control
{
    default float rotateTowards(final float current, final float wanted, final float maxSpeed) {
        final float f = Mth.degreesDifference(current, wanted);
        final float f2 = Mth.clamp(f, -maxSpeed, maxSpeed);
        return current + f2;
    }
}
