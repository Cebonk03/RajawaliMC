// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import java.util.function.IntConsumer;
import java.util.function.Consumer;
import java.util.Collection;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;

public interface StarLightLightingProvider
{
    StarLightInterface starlight$getLightEngine();
    
    void starlight$clientUpdateLight(final LightLayer p0, final SectionPos p1, final DataLayer p2, final boolean p3);
    
    void starlight$clientRemoveLightData(final ChunkPos p0);
    
    void starlight$clientChunkLoad(final ChunkPos p0, final LevelChunk p1);
    
    default int starlight$serverRelightChunks(final Collection<ChunkPos> chunks, final Consumer<ChunkPos> chunkLightCallback, final IntConsumer onComplete) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
}
