// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.structure;

import org.jetbrains.annotations.NotNull;

record StructureBounds(@NotNull ChunkBound a, @NotNull ChunkBound b) {
    @NotNull
    public ChunkBound a() {
        return this.a;
    }
    
    @NotNull
    public ChunkBound b() {
        return this.b;
    }
    
    record ChunkBound(int x, int y) {}
}
