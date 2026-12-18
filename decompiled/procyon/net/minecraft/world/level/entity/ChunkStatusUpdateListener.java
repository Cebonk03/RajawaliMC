// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.ChunkPos;

@FunctionalInterface
public interface ChunkStatusUpdateListener
{
    void onChunkStatusChange(final ChunkPos p0, final FullChunkStatus p1);
}
