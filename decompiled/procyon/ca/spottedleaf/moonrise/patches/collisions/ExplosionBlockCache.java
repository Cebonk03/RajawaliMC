// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.collisions;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public final class ExplosionBlockCache
{
    public final long key;
    public final BlockPos immutablePos;
    public final BlockState blockState;
    public final FluidState fluidState;
    public final float resistance;
    public final boolean outOfWorld;
    public Boolean shouldExplode;
    public VoxelShape cachedCollisionShape;
    
    public ExplosionBlockCache(final long key, final BlockPos immutablePos, final BlockState blockState, final FluidState fluidState, final float resistance, final boolean outOfWorld) {
        this.key = key;
        this.immutablePos = immutablePos;
        this.blockState = blockState;
        this.fluidState = fluidState;
        this.resistance = resistance;
        this.outOfWorld = outOfWorld;
    }
}
