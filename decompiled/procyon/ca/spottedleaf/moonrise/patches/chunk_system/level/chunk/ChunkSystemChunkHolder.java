// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import net.minecraft.world.level.chunk.LevelChunk;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;

public interface ChunkSystemChunkHolder
{
    NewChunkHolder moonrise$getRealChunkHolder();
    
    void moonrise$setRealChunkHolder(final NewChunkHolder p0);
    
    void moonrise$addReceivedChunk(final ServerPlayer p0);
    
    void moonrise$removeReceivedChunk(final ServerPlayer p0);
    
    boolean moonrise$hasChunkBeenSent();
    
    boolean moonrise$hasChunkBeenSent(final ServerPlayer p0);
    
    List<ServerPlayer> moonrise$getPlayers(final boolean p0);
    
    LevelChunk moonrise$getFullChunk();
}
