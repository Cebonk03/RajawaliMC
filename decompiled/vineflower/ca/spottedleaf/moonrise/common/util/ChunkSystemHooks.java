package ca.spottedleaf.moonrise.common.util;

import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemHooks {
   void scheduleChunkTask(ServerLevel var1, int var2, int var3, Runnable var4);

   void scheduleChunkTask(ServerLevel var1, int var2, int var3, Runnable var4, Priority var5);

   void scheduleChunkLoad(ServerLevel var1, int var2, int var3, boolean var4, ChunkStatus var5, boolean var6, Priority var7, Consumer<ChunkAccess> var8);

   void scheduleChunkLoad(ServerLevel var1, int var2, int var3, ChunkStatus var4, boolean var5, Priority var6, Consumer<ChunkAccess> var7);

   void scheduleTickingState(ServerLevel var1, int var2, int var3, FullChunkStatus var4, boolean var5, Priority var6, Consumer<LevelChunk> var7);

   List<ChunkHolder> getVisibleChunkHolders(ServerLevel var1);

   List<ChunkHolder> getUpdatingChunkHolders(ServerLevel var1);

   int getVisibleChunkHolderCount(ServerLevel var1);

   int getUpdatingChunkHolderCount(ServerLevel var1);

   boolean hasAnyChunkHolders(ServerLevel var1);

   boolean screenEntity(ServerLevel var1, Entity var2, boolean var3, boolean var4);

   void onChunkHolderCreate(ServerLevel var1, ChunkHolder var2);

   void onChunkHolderDelete(ServerLevel var1, ChunkHolder var2);

   void onChunkPreBorder(LevelChunk var1, ChunkHolder var2);

   void onChunkBorder(LevelChunk var1, ChunkHolder var2);

   void onChunkNotBorder(LevelChunk var1, ChunkHolder var2);

   void onChunkPostNotBorder(LevelChunk var1, ChunkHolder var2);

   void onChunkTicking(LevelChunk var1, ChunkHolder var2);

   void onChunkNotTicking(LevelChunk var1, ChunkHolder var2);

   void onChunkEntityTicking(LevelChunk var1, ChunkHolder var2);

   void onChunkNotEntityTicking(LevelChunk var1, ChunkHolder var2);

   ChunkHolder getUnloadingChunkHolder(ServerLevel var1, int var2, int var3);

   int getSendViewDistance(ServerPlayer var1);

   int getViewDistance(ServerPlayer var1);

   int getTickViewDistance(ServerPlayer var1);

   void addPlayerToDistanceMaps(ServerLevel var1, ServerPlayer var2);

   void removePlayerFromDistanceMaps(ServerLevel var1, ServerPlayer var2);

   void updateMaps(ServerLevel var1, ServerPlayer var2);

   long[] getCounterTypesUncached(TicketType var1);
}
