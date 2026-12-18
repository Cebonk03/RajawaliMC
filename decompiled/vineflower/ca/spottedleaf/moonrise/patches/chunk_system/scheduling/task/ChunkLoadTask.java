package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.patches.chunk_system.ChunkSystemConverters;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChunkLoadTask extends ChunkProgressionTask {
   private static final Logger LOGGER = LoggerFactory.getLogger(ChunkLoadTask.class);
   private final NewChunkHolder chunkHolder;
   private final ChunkLoadTask.ChunkDataLoadTask loadTask;
   private volatile boolean cancelled;
   private NewChunkHolder.GenericDataLoadTaskCallback entityLoadTask;
   private NewChunkHolder.GenericDataLoadTaskCallback poiLoadTask;
   private GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> loadResult;
   private final AtomicInteger taskCountToComplete = new AtomicInteger(3);
   private boolean scheduled;

   public ChunkLoadTask(ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, NewChunkHolder chunkHolder, Priority priority) {
      super(scheduler, world, chunkX, chunkZ);
      this.chunkHolder = chunkHolder;
      this.loadTask = new ChunkLoadTask.ChunkDataLoadTask(scheduler, world, chunkX, chunkZ, priority);
      this.loadTask.addCallback(result -> {
         this.loadResult = result;
         this.tryCompleteLoad();
      });
   }

   private void tryCompleteLoad() {
      int count = this.taskCountToComplete.decrementAndGet();
      if (count == 0) {
         GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> result = this.cancelled ? null : this.loadResult;
         this.complete(result == null ? null : result.left(), result == null ? null : result.right());
      } else if (count < 0) {
         throw new IllegalStateException("Called tryCompleteLoad() too many times");
      }
   }

   @Override
   public ChunkStatus getTargetStatus() {
      return ChunkStatus.EMPTY;
   }

   @Override
   public boolean isScheduled() {
      return this.scheduled;
   }

   @Override
   public void schedule() {
      Consumer<GenericDataLoadTask.TaskResult<?, ?>> scheduleLoadTask = result -> this.tryCompleteLoad();
      ReentrantAreaLock.Node schedulingLock = super.scheduler.schedulingLockArea.lock(super.chunkX, super.chunkZ);

      NewChunkHolder.GenericDataLoadTaskCallback entityLoadTask;
      NewChunkHolder.GenericDataLoadTaskCallback poiLoadTask;
      try {
         if (this.scheduled) {
            throw new IllegalStateException("schedule() called twice");
         }

         this.scheduled = true;
         if (this.cancelled) {
            return;
         }

         if (!this.chunkHolder.isEntityChunkNBTLoaded()) {
            entityLoadTask = this.chunkHolder.getOrLoadEntityData(scheduleLoadTask);
         } else {
            entityLoadTask = null;
            this.tryCompleteLoad();
         }

         if (!this.chunkHolder.isPoiChunkLoaded()) {
            poiLoadTask = this.chunkHolder.getOrLoadPoiData(scheduleLoadTask);
         } else {
            poiLoadTask = null;
            this.tryCompleteLoad();
         }

         this.entityLoadTask = entityLoadTask;
         this.poiLoadTask = poiLoadTask;
      } finally {
         super.scheduler.schedulingLockArea.unlock(schedulingLock);
      }

      if (entityLoadTask != null) {
         entityLoadTask.schedule();
      }

      if (poiLoadTask != null) {
         poiLoadTask.schedule();
      }

      this.loadTask.schedule(false);
   }

   @Override
   public void cancel() {
      ReentrantAreaLock.Node schedulingLock = super.scheduler.schedulingLockArea.lock(super.chunkX, super.chunkZ);

      boolean scheduled;
      try {
         scheduled = this.scheduled;
         this.cancelled = true;
      } finally {
         super.scheduler.schedulingLockArea.unlock(schedulingLock);
      }

      if (scheduled) {
         if (this.entityLoadTask != null && this.entityLoadTask.cancel()) {
            this.tryCompleteLoad();
         }

         if (this.poiLoadTask != null && this.poiLoadTask.cancel()) {
            this.tryCompleteLoad();
         }
      } else {
         this.tryCompleteLoad();
         this.tryCompleteLoad();
      }

      this.loadTask.cancel();
   }

   @Override
   public Priority getPriority() {
      return this.loadTask.getPriority();
   }

   @Override
   public void lowerPriority(Priority priority) {
      ChunkLoadTask.EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
      if (entityLoad != null) {
         entityLoad.lowerPriority(priority);
      }

      ChunkLoadTask.PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
      if (poiLoad != null) {
         poiLoad.lowerPriority(priority);
      }

      this.loadTask.lowerPriority(priority);
   }

   @Override
   public void setPriority(Priority priority) {
      ChunkLoadTask.EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
      if (entityLoad != null) {
         entityLoad.setPriority(priority);
      }

      ChunkLoadTask.PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
      if (poiLoad != null) {
         poiLoad.setPriority(priority);
      }

      this.loadTask.setPriority(priority);
   }

   @Override
   public void raisePriority(Priority priority) {
      ChunkLoadTask.EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
      if (entityLoad != null) {
         entityLoad.raisePriority(priority);
      }

      ChunkLoadTask.PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
      if (poiLoad != null) {
         poiLoad.raisePriority(priority);
      }

      this.loadTask.raisePriority(priority);
   }

   protected abstract static class CallbackDataLoadTask<OnMain, FinalCompletion> extends GenericDataLoadTask<OnMain, FinalCompletion> {
      private GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> result;
      private final MultiThreadedQueue<Consumer<GenericDataLoadTask.TaskResult<FinalCompletion, Throwable>>> waiters = new MultiThreadedQueue<>();
      protected volatile boolean completed;
      protected static final VarHandle COMPLETED_HANDLE = ConcurrentUtil.getVarHandle(ChunkLoadTask.CallbackDataLoadTask.class, "completed", boolean.class);

      protected CallbackDataLoadTask(
         ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority
      ) {
         super(scheduler, world, chunkX, chunkZ, type, priority);
      }

      public void addCallback(Consumer<GenericDataLoadTask.TaskResult<FinalCompletion, Throwable>> consumer) {
         if (!this.waiters.add(consumer)) {
            try {
               consumer.accept(this.result);
            } catch (Throwable throwable) {
               super.scheduler
                  .unrecoverableChunkSystemFailure(
                     super.chunkX,
                     super.chunkZ,
                     Map.of(
                        "Consumer",
                        ChunkTaskScheduler.stringIfNull(consumer),
                        "Completed throwable",
                        ChunkTaskScheduler.stringIfNull(this.result.right()),
                        "CallbackDataLoadTask impl",
                        this.getClass().getName()
                     ),
                     throwable
                  );
            }
         }
      }

      @Override
      protected void onComplete(GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> result) {
         if ((boolean)COMPLETED_HANDLE.getAndSet((ChunkLoadTask.CallbackDataLoadTask)this, (boolean)true)) {
            throw new IllegalStateException("Already completed");
         }

         this.result = result;

         Consumer<GenericDataLoadTask.TaskResult<FinalCompletion, Throwable>> consumer;
         while ((consumer = this.waiters.pollOrBlockAdds()) != null) {
            try {
               consumer.accept(result);
            } catch (Throwable throwable) {
               super.scheduler
                  .unrecoverableChunkSystemFailure(
                     super.chunkX,
                     super.chunkZ,
                     Map.of(
                        "Consumer",
                        ChunkTaskScheduler.stringIfNull(consumer),
                        "Completed throwable",
                        ChunkTaskScheduler.stringIfNull(result.right()),
                        "CallbackDataLoadTask impl",
                        this.getClass().getName()
                     ),
                     throwable
                  );
               return;
            }
         }
      }
   }

   private static final class ChunkDataLoadTask extends ChunkLoadTask.CallbackDataLoadTask<ChunkLoadTask.ReadChunk, ChunkAccess> {
      private ChunkDataLoadTask(ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, Priority priority) {
         super(scheduler, world, chunkX, chunkZ, MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, priority);
      }

      @Override
      protected boolean hasOffMain() {
         return true;
      }

      @Override
      protected boolean hasOnMain() {
         return true;
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOffMain(Runnable run, Priority priority) {
         return super.scheduler.loadExecutor.createTask(run, priority);
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOnMain(Runnable run, Priority priority) {
         return super.scheduler.createChunkTask(super.chunkX, super.chunkZ, run, priority);
      }

      protected GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> completeOnMainOffMain(ChunkLoadTask.ReadChunk data, Throwable throwable) {
         if (throwable != null) {
            return new GenericDataLoadTask.TaskResult<>(null, throwable);
         } else if (data == null || data.protoChunk() == null) {
            return new GenericDataLoadTask.TaskResult<>(this.getEmptyChunk(), null);
         } else {
            return !PlatformHooks.get().hasMainChunkLoadHook() ? new GenericDataLoadTask.TaskResult<>(data.protoChunk(), null) : null;
         }
      }

      private ProtoChunk getEmptyChunk() {
         return new ProtoChunk(
            new ChunkPos(super.chunkX, super.chunkZ), UpgradeData.EMPTY, super.world, super.world.palettedContainerFactory(), (BlendingData)null
         );
      }

      @Override
      protected GenericDataLoadTask.TaskResult<ChunkLoadTask.ReadChunk, Throwable> runOffMain(CompoundTag data, Throwable throwable) {
         if (throwable != null) {
            ChunkLoadTask.LOGGER.error("Failed to load chunk data for task: " + this.toString() + ", chunk data will be lost", throwable);
            return new GenericDataLoadTask.TaskResult<>(null, null);
         }

         if (data == null) {
            return new GenericDataLoadTask.TaskResult<>(null, null);
         }

         try {
            CompoundTag converted = super.world.getChunkSource().chunkMap.upgradeChunkTag(data);
            SerializableChunkData chunkData = SerializableChunkData.parse(super.world, super.world.palettedContainerFactory(), converted);
            if (chunkData == null) {
               ChunkLoadTask.LOGGER.error("Deserialized chunk for task: " + this.toString() + " produced null, chunk data will be lost?");
            }

            ProtoChunk chunk = chunkData == null
               ? null
               : chunkData.read(
                  super.world, super.world.getPoiManager(), super.world.getChunkSource().chunkMap.storageInfo(), new ChunkPos(super.chunkX, super.chunkZ)
               );
            return new GenericDataLoadTask.TaskResult<>(new ChunkLoadTask.ReadChunk(chunk, chunkData), null);
         } catch (Throwable thr2) {
            ChunkLoadTask.LOGGER.error("Failed to parse chunk data for task: " + this.toString() + ", chunk data will be lost", thr2);
            return new GenericDataLoadTask.TaskResult<>(null, null);
         }
      }

      protected GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> runOnMain(ChunkLoadTask.ReadChunk data, Throwable throwable) {
         PlatformHooks.get().mainChunkLoad(data.protoChunk(), data.chunkData());
         return new GenericDataLoadTask.TaskResult<>(data.protoChunk(), null);
      }
   }

   public static final class EntityDataLoadTask extends ChunkLoadTask.CallbackDataLoadTask<CompoundTag, CompoundTag> {
      public EntityDataLoadTask(ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, Priority priority) {
         super(scheduler, world, chunkX, chunkZ, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, priority);
      }

      @Override
      protected boolean hasOffMain() {
         return true;
      }

      @Override
      protected boolean hasOnMain() {
         return false;
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOffMain(Runnable run, Priority priority) {
         return super.scheduler.loadExecutor.createTask(run, priority);
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOnMain(Runnable run, Priority priority) {
         throw new UnsupportedOperationException();
      }

      protected GenericDataLoadTask.TaskResult<CompoundTag, Throwable> completeOnMainOffMain(CompoundTag data, Throwable throwable) {
         throw new UnsupportedOperationException();
      }

      @Override
      protected GenericDataLoadTask.TaskResult<CompoundTag, Throwable> runOffMain(CompoundTag data, Throwable throwable) {
         if (throwable != null) {
            ChunkLoadTask.LOGGER.error("Failed to load entity data for task: " + this.toString() + ", entity data will be lost", throwable);
            return new GenericDataLoadTask.TaskResult<>(null, null);
         }

         if (data != null && !data.isEmpty()) {
            try {
               return new GenericDataLoadTask.TaskResult<>(ChunkSystemConverters.convertEntityChunkCompoundTag(data, super.world), null);
            } catch (Throwable thr2) {
               ChunkLoadTask.LOGGER.error("Failed to run converters for entity data for task: " + this.toString() + ", entity data will be lost", thr2);
               return new GenericDataLoadTask.TaskResult<>(null, thr2);
            }
         } else {
            return new GenericDataLoadTask.TaskResult<>(null, null);
         }
      }

      protected GenericDataLoadTask.TaskResult<CompoundTag, Throwable> runOnMain(CompoundTag data, Throwable throwable) {
         throw new UnsupportedOperationException();
      }
   }

   public static final class PoiDataLoadTask extends ChunkLoadTask.CallbackDataLoadTask<PoiChunk, PoiChunk> {
      public PoiDataLoadTask(ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, Priority priority) {
         super(scheduler, world, chunkX, chunkZ, MoonriseRegionFileIO.RegionFileType.POI_DATA, priority);
      }

      @Override
      protected boolean hasOffMain() {
         return true;
      }

      @Override
      protected boolean hasOnMain() {
         return false;
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOffMain(Runnable run, Priority priority) {
         return super.scheduler.loadExecutor.createTask(run, priority);
      }

      @Override
      protected PrioritisedExecutor.PrioritisedTask createOnMain(Runnable run, Priority priority) {
         throw new UnsupportedOperationException();
      }

      protected GenericDataLoadTask.TaskResult<PoiChunk, Throwable> completeOnMainOffMain(PoiChunk data, Throwable throwable) {
         throw new UnsupportedOperationException();
      }

      @Override
      protected GenericDataLoadTask.TaskResult<PoiChunk, Throwable> runOffMain(CompoundTag data, Throwable throwable) {
         if (throwable != null) {
            ChunkLoadTask.LOGGER.error("Failed to load poi data for task: " + this.toString() + ", poi data will be lost", throwable);
            return new GenericDataLoadTask.TaskResult<>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
         }

         if (data != null && !data.isEmpty()) {
            try {
               CompoundTag converted = ChunkSystemConverters.convertPoiCompoundTag(data, super.world);
               return new GenericDataLoadTask.TaskResult<>(PoiChunk.parse(super.world, super.chunkX, super.chunkZ, converted), null);
            } catch (Throwable thr2) {
               ChunkLoadTask.LOGGER.error("Failed to run parse poi data for task: " + this.toString() + ", poi data will be lost", thr2);
               return new GenericDataLoadTask.TaskResult<>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
            }
         } else {
            return new GenericDataLoadTask.TaskResult<>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
         }
      }

      protected GenericDataLoadTask.TaskResult<PoiChunk, Throwable> runOnMain(PoiChunk data, Throwable throwable) {
         throw new UnsupportedOperationException();
      }
   }

   private record ReadChunk(ProtoChunk protoChunk, SerializableChunkData chunkData) {
   }
}
