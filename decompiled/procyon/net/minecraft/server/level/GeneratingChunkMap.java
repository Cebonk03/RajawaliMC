// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.status.ChunkStep;

public interface GeneratingChunkMap
{
    GenerationChunkHolder acquireGeneration(final long p0);
    
    void releaseGeneration(final GenerationChunkHolder p0);
    
    CompletableFuture<ChunkAccess> applyStep(final GenerationChunkHolder p0, final ChunkStep p1, final StaticCache2D<GenerationChunkHolder> p2);
    
    ChunkGenerationTask scheduleGenerationTask(final ChunkStatus p0, final ChunkPos p1);
    
    void runGenerationTasks();
}
