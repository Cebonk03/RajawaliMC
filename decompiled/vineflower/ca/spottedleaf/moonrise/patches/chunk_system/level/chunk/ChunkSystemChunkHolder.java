package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkSystemChunkHolder {
   NewChunkHolder moonrise$getRealChunkHolder();

   void moonrise$setRealChunkHolder(NewChunkHolder var1);

   void moonrise$addReceivedChunk(ServerPlayer var1);

   void moonrise$removeReceivedChunk(ServerPlayer var1);

   boolean moonrise$hasChunkBeenSent();

   boolean moonrise$hasChunkBeenSent(ServerPlayer var1);

   List<ServerPlayer> moonrise$getPlayers(boolean var1);

   LevelChunk moonrise$getFullChunk();
}
