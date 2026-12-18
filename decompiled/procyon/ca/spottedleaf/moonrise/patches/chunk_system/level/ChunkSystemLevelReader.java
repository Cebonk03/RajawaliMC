// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemLevelReader
{
    ChunkAccess moonrise$syncLoadNonFull(final int p0, final int p1, final ChunkStatus p2);
}
