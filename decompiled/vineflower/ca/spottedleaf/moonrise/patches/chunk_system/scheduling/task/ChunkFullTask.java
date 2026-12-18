package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.lang.invoke.VarHandle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChunkFullTask extends ChunkProgressionTask implements Runnable {
   private static final Logger LOGGER = LoggerFactory.getLogger(ChunkFullTask.class);
   private final NewChunkHolder chunkHolder;
   private final ChunkAccess fromChunk;
   private final PrioritisedExecutor.PrioritisedTask convertToFullTask;
   protected volatile boolean scheduled;
   protected static final VarHandle SCHEDULED_HANDLE = ConcurrentUtil.getVarHandle(ChunkFullTask.class, "scheduled", boolean.class);

   public ChunkFullTask(
      ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, NewChunkHolder chunkHolder, ChunkAccess fromChunk, Priority priority
   ) {
      super(scheduler, world, chunkX, chunkZ);
      this.chunkHolder = chunkHolder;
      this.fromChunk = fromChunk;
      this.convertToFullTask = scheduler.createChunkTask(chunkX, chunkZ, this, priority);
   }

   @Override
   public ChunkStatus getTargetStatus() {
      return ChunkStatus.FULL;
   }

   @Override
   public void run() {
      PlatformHooks platformHooks = PlatformHooks.get();

      LevelChunk chunk;
      try {
         PoiChunk poiChunk = this.chunkHolder.getPoiChunk();
         if (poiChunk == null) {
            LOGGER.error("Expected poi chunk to be loaded with chunk for task " + this.toString());
         } else {
            poiChunk.load();
            super.world.getPoiManager().moonrise$checkConsistency(this.fromChunk);
         }

         if (this.fromChunk instanceof ImposterProtoChunk wrappedFull) {
            chunk = wrappedFull.getWrapped();
         } else {
            ServerLevel world = super.world;
            ProtoChunk protoChunk = (ProtoChunk)this.fromChunk;
            chunk = new LevelChunk(super.world, protoChunk, unused -> PlatformHooks.get().postLoadProtoChunk(world, protoChunk));
            this.chunkHolder.replaceProtoChunk(new ImposterProtoChunk(chunk, false));
         }

         chunk.moonrise$setChunkHolder(this.chunkHolder);
         NewChunkHolder chunkHolder = this.chunkHolder;
         chunk.chunkFullStatus = chunkHolder.getChunkStatus();

         try {
            platformHooks.setCurrentlyLoading(this.chunkHolder.vanillaChunkHolder, chunk);
            chunk.runPostLoad();
            super.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getOrCreateEntityChunk(super.chunkX, super.chunkZ, false);
            chunk.setLoaded(true);
            chunk.registerAllBlockEntitiesAfterLevelLoad();
            chunk.registerTickContainerInLevel(super.world);
            chunk.setUnsavedListener(super.world.getChunkSource().chunkMap.worldGenContext.unsavedListener());
            platformHooks.chunkFullStatusComplete(chunk, (ProtoChunk)this.fromChunk);
         } finally {
            platformHooks.setCurrentlyLoading(this.chunkHolder.vanillaChunkHolder, null);
         }
      } catch (Throwable throwable) {
         this.complete(null, throwable);
         return;
      }

      this.complete(chunk, null);
   }

   @Override
   public boolean isScheduled() {
      return this.scheduled;
   }

   @Override
   public void schedule() {
      if ((boolean)SCHEDULED_HANDLE.getAndSet((ChunkFullTask)this, (boolean)true)) {
         throw new IllegalStateException("Cannot double call schedule()");
      }

      this.convertToFullTask.queue();
   }

   @Override
   public void cancel() {
      if (this.convertToFullTask.cancel()) {
         this.complete(null, null);
      }
   }

   @Override
   public Priority getPriority() {
      return this.convertToFullTask.getPriority();
   }

   @Override
   public void lowerPriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      this.convertToFullTask.lowerPriority(priority);
   }

   @Override
   public void setPriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      this.convertToFullTask.setPriority(priority);
   }

   @Override
   public void raisePriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      this.convertToFullTask.raisePriority(priority);
   }
}
