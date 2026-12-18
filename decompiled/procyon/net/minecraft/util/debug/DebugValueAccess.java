// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import java.util.function.BiConsumer;

public interface DebugValueAccess
{
     <T> void forEachChunk(final DebugSubscription<T> p0, final BiConsumer<ChunkPos, T> p1);
    
     <T> T getChunkValue(final DebugSubscription<T> p0, final ChunkPos p1);
    
     <T> void forEachBlock(final DebugSubscription<T> p0, final BiConsumer<BlockPos, T> p1);
    
     <T> T getBlockValue(final DebugSubscription<T> p0, final BlockPos p1);
    
     <T> void forEachEntity(final DebugSubscription<T> p0, final BiConsumer<Entity, T> p1);
    
     <T> T getEntityValue(final DebugSubscription<T> p0, final Entity p1);
    
     <T> void forEachEvent(final DebugSubscription<T> p0, final EventVisitor<T> p1);
    
    @FunctionalInterface
    public interface EventVisitor<T>
    {
        void accept(final T p0, final int p1, final int p2);
    }
}
