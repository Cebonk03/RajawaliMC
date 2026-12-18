// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.flag;

public class FeatureFlag
{
    public final FeatureFlagUniverse universe;
    public final long mask;
    
    FeatureFlag(final FeatureFlagUniverse universe, final int maskBit) {
        this.universe = universe;
        this.mask = 1L << maskBit;
    }
}
