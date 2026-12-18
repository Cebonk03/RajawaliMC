package ca.spottedleaf.moonrise.common;

import ca.spottedleaf.moonrise.common.util.ChunkSystemHooks;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixer;
import java.util.List;
import java.util.ServiceLoader;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

public interface PlatformHooks extends ChunkSystemHooks {
   static PlatformHooks get() {
      return PlatformHooks.Holder.INSTANCE;
   }

   String getBrand();

   int getLightEmission(BlockState var1, BlockGetter var2, BlockPos var3);

   Predicate<BlockState> maybeHasLightEmission();

   boolean hasCurrentlyLoadingChunk();

   LevelChunk getCurrentlyLoadingChunk(GenerationChunkHolder var1);

   void setCurrentlyLoading(GenerationChunkHolder var1, LevelChunk var2);

   void chunkFullStatusComplete(LevelChunk var1, ProtoChunk var2);

   boolean allowAsyncTicketUpdates();

   void onChunkHolderTicketChange(ServerLevel var1, ChunkHolder var2, int var3, int var4);

   void chunkUnloadFromWorld(LevelChunk var1);

   void chunkSyncSave(ServerLevel var1, ChunkAccess var2, SerializableChunkData var3);

   void onChunkWatch(ServerLevel var1, LevelChunk var2, ServerPlayer var3);

   void onChunkUnWatch(ServerLevel var1, ChunkPos var2, ServerPlayer var3);

   void addToGetEntities(Level var1, Entity var2, AABB var3, Predicate<? super Entity> var4, List<Entity> var5);

   <T extends Entity> void addToGetEntities(Level var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4, List<? super T> var5, int var6);

   void entityMove(Entity var1, long var2, long var4);

   boolean configFixMC224294();

   boolean configAutoConfigSendDistance();

   double configPlayerMaxLoadRate();

   double configPlayerMaxGenRate();

   double configPlayerMaxSendRate();

   int configPlayerMaxConcurrentLoads();

   int configPlayerMaxConcurrentGens();

   long configAutoSaveInterval(ServerLevel var1);

   int configMaxAutoSavePerTick(ServerLevel var1);

   boolean configFixMC159283();

   boolean forceNoSave(ChunkAccess var1);

   CompoundTag convertNBT(DSL.TypeReference var1, DataFixer var2, CompoundTag var3, int var4, int var5);

   boolean hasMainChunkLoadHook();

   void mainChunkLoad(ChunkAccess var1, SerializableChunkData var2);

   List<Entity> modifySavedEntities(ServerLevel var1, int var2, int var3, List<Entity> var4);

   void unloadEntity(Entity var1);

   void postLoadProtoChunk(ServerLevel var1, ProtoChunk var2);

   int modifyEntityTrackingRange(Entity var1, int var2);

   boolean addTicketForEnderPearls(ServerLevel var1);

   final class Holder {
      private static final PlatformHooks INSTANCE = ServiceLoader.load(PlatformHooks.class, PlatformHooks.class.getClassLoader())
         .findFirst()
         .orElseThrow(() -> new RuntimeException("Failed to locate PlatformHooks"));

      private Holder() {
      }
   }
}
