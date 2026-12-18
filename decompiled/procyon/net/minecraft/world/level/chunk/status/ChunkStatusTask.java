// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;

@FunctionalInterface
public interface ChunkStatusTask
{
    CompletableFuture<ChunkAccess> doWork(final WorldGenContext p0, final ChunkStep p1, final StaticCache2D<GenerationChunkHolder> p2, final ChunkAccess p3);
}
