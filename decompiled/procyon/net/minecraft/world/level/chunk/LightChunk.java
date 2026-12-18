// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.BlockGetter;

public interface LightChunk extends BlockGetter
{
    void findBlockLightSources(final BiConsumer<BlockPos, BlockState> p0);
    
    ChunkSkyLightSources getSkyLightSources();
}
