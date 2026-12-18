/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.collisions.util;

import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public final class FluidOcclusionCacheKey {
    private final BlockState first;
    private final BlockState second;
    private final Direction direction;
    private final boolean result;
    private final int hash;
    private static transient /* synthetic */ String kQtODEWIxw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FluidOcclusionCacheKey(BlockState first, BlockState second, Direction direction, boolean result) {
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

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object o) {
        if (!(o instanceof FluidOcclusionCacheKey)) return false;
        FluidOcclusionCacheKey fluidOcclusionCacheKey = (FluidOcclusionCacheKey)o;
        if (this.first != fluidOcclusionCacheKey.first) return false;
        if (this.second != fluidOcclusionCacheKey.second) return false;
        if (this.direction != fluidOcclusionCacheKey.direction) return false;
        return true;
    }

    public int hashCode() {
        return this.hash;
    }

    public String toString() {
        return "FluidOcclusionCacheKey[first=" + String.valueOf(this.first) + ", second=" + String.valueOf(this.second) + ", direction=" + String.valueOf(this.direction) + ", result=" + this.result + "]";
    }
}

