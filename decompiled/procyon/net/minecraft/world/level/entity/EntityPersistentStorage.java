// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.ChunkPos;

public interface EntityPersistentStorage<T> extends AutoCloseable
{
    CompletableFuture<ChunkEntities<T>> loadEntities(final ChunkPos p0);
    
    void storeEntities(final ChunkEntities<T> p0);
    
    void flush(final boolean p0);
    
    default void close() throws IOException {
    }
}
