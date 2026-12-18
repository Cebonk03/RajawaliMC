// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.material;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseChunk;

public interface WorldGenMaterialRule
{
    BlockState apply(final NoiseChunk p0, final int p1, final int p2, final int p3);
}
