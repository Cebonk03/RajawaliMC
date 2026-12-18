// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import net.minecraft.server.level.ChunkMap;

public interface ChunkSystemDistanceManager
{
    ChunkMap moonrise$getChunkMap();
    
    ChunkHolderManager moonrise$getChunkHolderManager();
}
