// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;
import java.util.function.Supplier;

@FunctionalInterface
public interface LegacyTagFixer
{
    public static final Supplier<LegacyTagFixer> EMPTY = () -> tag -> tag;
    
    CompoundTag applyFix(final CompoundTag p0);
    
    default void markChunkDone(final ChunkPos chunkPos) {
    }
    
    default int targetDataVersion() {
        return -1;
    }
}
