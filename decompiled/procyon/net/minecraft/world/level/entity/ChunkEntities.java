// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import java.util.stream.Stream;
import java.util.List;
import net.minecraft.world.level.ChunkPos;

public class ChunkEntities<T>
{
    private final ChunkPos pos;
    private final List<T> entities;
    
    public ChunkEntities(final ChunkPos pos, final List<T> entities) {
        this.pos = pos;
        this.entities = entities;
    }
    
    public ChunkPos getPos() {
        return this.pos;
    }
    
    public Stream<T> getEntities() {
        return this.entities.stream();
    }
    
    public boolean isEmpty() {
        return this.entities.isEmpty();
    }
}
