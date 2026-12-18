/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.collisions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ExplosionBlockCache {
    public final long key;
    public final BlockPos immutablePos;
    public final BlockState blockState;
    public final FluidState fluidState;
    public final float resistance;
    public final boolean outOfWorld;
    public Boolean shouldExplode;
    public VoxelShape cachedCollisionShape;
    private static transient /* synthetic */ String ulWqAyWKxq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ExplosionBlockCache(long key, BlockPos immutablePos, BlockState blockState, FluidState fluidState, float resistance, boolean outOfWorld) {
        this.key = key;
        this.immutablePos = immutablePos;
        this.blockState = blockState;
        this.fluidState = fluidState;
        this.resistance = resistance;
        this.outOfWorld = outOfWorld;
    }
}

