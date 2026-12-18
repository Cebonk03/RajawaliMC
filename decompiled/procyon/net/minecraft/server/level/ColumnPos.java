// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

record ColumnPos(int x, int z) {
    private static final long COORD_BITS = 32L;
    private static final long COORD_MASK = 4294967295L;
    
    public ChunkPos toChunkPos() {
        return new ChunkPos(SectionPos.blockToSectionCoord(this.x), SectionPos.blockToSectionCoord(this.z));
    }
    
    public long toLong() {
        return asLong(this.x, this.z);
    }
    
    public static long asLong(final int x, final int z) {
        return ((long)x & 0xFFFFFFFFL) | ((long)z & 0xFFFFFFFFL) << 32;
    }
    
    public static int getX(final long pos) {
        return (int)(pos & 0xFFFFFFFFL);
    }
    
    public static int getZ(final long pos) {
        return (int)(pos >>> 32 & 0xFFFFFFFFL);
    }
    
    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z;
    }
    
    @Override
    public int hashCode() {
        return ChunkPos.hash(this.x, this.z);
    }
}
