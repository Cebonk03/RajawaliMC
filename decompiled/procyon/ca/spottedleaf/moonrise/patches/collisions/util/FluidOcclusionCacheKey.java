// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.collisions.util;

import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public final class FluidOcclusionCacheKey
{
    private final BlockState first;
    private final BlockState second;
    private final Direction direction;
    private final boolean result;
    private final int hash;
    
    public FluidOcclusionCacheKey(final BlockState first, final BlockState second, final Direction direction, final boolean result) {
        this.first = first;
        this.second = second;
        this.direction = direction;
        this.result = result;
        this.hash = Objects.hash(first, second, direction, result);
    }
    
    public BlockState first() {
        return this.first;
    }
    
    public BlockState second() {
        return this.second;
    }
    
    public Direction direction() {
        return this.direction;
    }
    
    public boolean result() {
        return this.result;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o instanceof final FluidOcclusionCacheKey fluidOcclusionCacheKey) {
            if (this.first == fluidOcclusionCacheKey.first && this.second == fluidOcclusionCacheKey.second && this.direction == fluidOcclusionCacheKey.direction) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.hash;
    }
    
    @Override
    public String toString() {
        return "FluidOcclusionCacheKey[first=" + String.valueOf(this.first) + ", second=" + String.valueOf(this.second) + ", direction=" + String.valueOf(this.direction) + ", result=" + this.result;
    }
}
