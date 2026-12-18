// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level.progress;

import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

public interface ChunkLoadStatusView
{
    void moveTo(final ResourceKey<Level> p0, final ChunkPos p1);
    
    ChunkStatus get(final int p0, final int p1);
    
    int radius();
}
