// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;

public interface PositionalRandomFactory
{
    default RandomSource at(final BlockPos pos) {
        return this.at(pos.getX(), pos.getY(), pos.getZ());
    }
    
    default RandomSource fromHashOf(final Identifier name) {
        return this.fromHashOf(name.toString());
    }
    
    RandomSource fromHashOf(final String p0);
    
    RandomSource fromSeed(final long p0);
    
    RandomSource at(final int p0, final int p1, final int p2);
    
    @VisibleForTesting
    void parityConfigString(final StringBuilder p0);
}
