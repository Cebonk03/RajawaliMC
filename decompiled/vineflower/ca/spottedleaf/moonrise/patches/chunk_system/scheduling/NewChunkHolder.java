package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.concurrentutil.completable.Completable;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.misc.LazyRunnable;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkLoadTask;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.GenericDataLoadTask;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NewChunkHolder {
   private static final Logger LOGGER = LoggerFactory.getLogger(NewChunkHolder.class);
   public final ChunkData holderData;
   public final ServerLevel world;
   public final int chunkX;
   public final int chunkZ;
   public final ChunkTaskScheduler scheduler;
   private ChunkEntitySlices entityChunk;
   private CompoundTag pendingEntityChunk;
   private static final CompoundTag EMPTY_ENTITY_CHUNK = new CompoundTag();
   private ChunkLoadTask.EntityDataLoadTask entityDataLoadTask;
   private List<NewChunkHolder.GenericDataLoadTaskCallback> entityDataLoadTaskWaiters;
   private PoiChunk poiChunk;
   private ChunkLoadTask.PoiDataLoadTask poiDataLoadTask;
   private List<NewChunkHolder.GenericDataLoadTaskCallback> poiDataLoadTaskWaiters;
   private ChunkAccess currentChunk;
   private ChunkStatus currentGenStatus;
   private static final ChunkStatus[] ALL_STATUSES = ChunkStatus.getStatusList().toArray(new ChunkStatus[0]);
   private static final VarHandle CHUNK_COMPLETION_ARRAY_HANDLE = ConcurrentUtil.getArrayHandle(NewChunkHolder.ChunkCompletion[].class);
   private final NewChunkHolder.ChunkCompletion[] chunkCompletions = new NewChunkHolder.ChunkCompletion[ALL_STATUSES.length];
   private volatile NewChunkHolder.ChunkCompletion lastChunkCompletion;
   private ChunkStatus requestedGenStatus;
   private ChunkProgressionTask generationTask;
   private ChunkStatus generationTaskStatus;
   private final ReferenceLinkedOpenHashSet<NewChunkHolder> neighboursBlockingGenTask = new ReferenceLinkedOpenHashSet<>(4);
   private final Reference2ObjectLinkedOpenHashMap<NewChunkHolder, ChunkStatus> neighboursWaitingForUs = new Reference2ObjectLinkedOpenHashMap<>();
   private Priority priority = null;
   private boolean priorityLocked;
   private Priority neighbourRequestedPriority = null;
   private ChunkStatus failedGenStatus;
   private Throwable genTaskException;
   private Thread genTaskFailedThread;
   private boolean failedLightUpdate;
   private int oldTicketLevel = ChunkHolderManager.MAX_TICKET_LEVEL + 1;
   private int currentTicketLevel = ChunkHolderManager.MAX_TICKET_LEVEL + 1;
   public final ChunkHolder vanillaChunkHolder;
   private int totalNeighboursUsingThisChunk = 0;
   private boolean unloaded;
   private boolean inUnloadQueue = false;
   private NewChunkHolder.UnloadTask chunkDataUnload;
   private NewChunkHolder.UnloadTask entityDataUnload;
   private NewChunkHolder.UnloadTask poiDataUnload;
   private NewChunkHolder.UnloadState unloadState;
   static final int NEIGHBOUR_RADIUS = 2;
   private long fullNeighbourChunksLoadedBitset;
   private static final long CHUNK_LOADED_MASK_RAD0 = getLoadedMask(0);
   private static final long CHUNK_LOADED_MASK_RAD1 = getLoadedMask(1);
   private static final long CHUNK_LOADED_MASK_RAD2 = getLoadedMask(2);
   private FullChunkStatus pendingFullChunkStatus = FullChunkStatus.INACCESSIBLE;
   private FullChunkStatus currentFullChunkStatus = FullChunkStatus.INACCESSIBLE;
   private boolean processingFullStatus = false;
   private final Reference2ObjectOpenHashMap<ChunkStatus, List<Consumer<ChunkAccess>>> statusWaiters = new Reference2ObjectOpenHashMap<>();
   private final Reference2ObjectOpenHashMap<FullChunkStatus, List<Consumer<LevelChunk>>> fullStatusWaiters = new Reference2ObjectOpenHashMap<>();
   public long lastAutoSave;
   private static final MoonriseRegionFileIO.RegionFileType[] REGION_FILE_TYPES = MoonriseRegionFileIO.RegionFileType.values();
   private boolean lastEntitySaveNull;
   private boolean lastPoiSaveNull;

   ChunkEntitySlices loadInEntityChunk(boolean transientChunk) {
      TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot sync load entity data off-main");
      ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

      CompoundTag entityChunk;
      ChunkEntitySlices ret;
      try {
         if (this.entityChunk != null && (transientChunk || !this.entityChunk.isTransient())) {
            return this.entityChunk;
         }

         CompoundTag pendingEntityChunk = this.pendingEntityChunk;
         if (!transientChunk && pendingEntityChunk == null) {
            throw new IllegalStateException("Must load entity data from disk before loading in the entity chunk!");
         }

         if (this.entityChunk == null) {
            ret = this.entityChunk = new ChunkEntitySlices(
               this.world,
               this.chunkX,
               this.chunkZ,
               this.getChunkStatus(),
               this.holderData,
               WorldUtil.getMinSection(this.world),
               WorldUtil.getMaxSection(this.world)
            );
            ret.setTransient(transientChunk);
            this.world.moonrise$getEntityLookup().entitySectionLoad(this.chunkX, this.chunkZ, ret);
         } else {
            ret = this.entityChunk;
            this.entityChunk.setTransient(false);
         }

         if (!transientChunk) {
            this.pendingEntityChunk = null;
            entityChunk = pendingEntityChunk == EMPTY_ENTITY_CHUNK ? null : pendingEntityChunk;
         } else {
            entityChunk = null;
         }
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }

      if (!transientChunk && entityChunk != null) {
         ChunkPos pos = new ChunkPos(this.chunkX, this.chunkZ);
         List<Entity> entities = ChunkEntitySlices.readEntities(this.world, pos, entityChunk);
         this.world.moonrise$getEntityLookup().addEntityChunkEntities(entities, pos);
      }

      return ret;
   }

   public ChunkLoadTask.EntityDataLoadTask getEntityDataLoadTask() {
      return this.entityDataLoadTask;
   }

   public boolean isEntityChunkNBTLoaded() {
      return this.entityChunk != null && !this.entityChunk.isTransient() || this.pendingEntityChunk != null;
   }

   private void completeEntityLoad(GenericDataLoadTask.TaskResult<CompoundTag, Throwable> result) {
      ChunkLoadTask.EntityDataLoadTask entityDataLoadTask = null;
      boolean scheduleEntityTask = false;
      ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

      List<NewChunkHolder.GenericDataLoadTaskCallback> completeWaiters;
      try {
         List<NewChunkHolder.GenericDataLoadTaskCallback> waiters = this.entityDataLoadTaskWaiters;
         this.entityDataLoadTask = null;
         if (result != null) {
            this.entityDataLoadTaskWaiters = null;
            this.pendingEntityChunk = result.left() == null ? EMPTY_ENTITY_CHUNK : result.left();
            if (result.right() != null) {
               LOGGER.error("Unhandled entity data load exception, data data will be lost: ", result.right());
            }

            for (NewChunkHolder.GenericDataLoadTaskCallback callback : waiters) {
               callback.markCompleted();
            }

            completeWaiters = waiters;
         } else {
            completeWaiters = null;
            if (waiters.isEmpty()) {
               this.entityDataLoadTaskWaiters = null;
            } else {
               entityDataLoadTask = this.entityDataLoadTask = new ChunkLoadTask.EntityDataLoadTask(
                  this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL)
               );
               entityDataLoadTask.addCallback(this::completeEntityLoad);

               for (NewChunkHolder.GenericDataLoadTaskCallback callback : waiters) {
                  scheduleEntityTask |= entityDataLoadTask.schedule(true);
               }
            }
         }
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }

      if (scheduleEntityTask) {
         entityDataLoadTask.scheduleNow();
      }

      if (completeWaiters != null) {
         for (NewChunkHolder.GenericDataLoadTaskCallback callback : completeWaiters) {
            callback.acceptCompleted(result);
         }
      }

      schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

      try {
         this.checkUnload();
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }
   }

   public NewChunkHolder.GenericDataLoadTaskCallback getOrLoadEntityData(Consumer<GenericDataLoadTask.TaskResult<CompoundTag, Throwable>> consumer) {
      if (this.isEntityChunkNBTLoaded()) {
         throw new IllegalStateException("Cannot load entity data, it is already loaded");
      }

      if (!this.scheduler.schedulingLockArea.isHeldByCurrentThread(this.chunkX, this.chunkZ)) {
         throw new IllegalStateException("Must hold scheduling lock");
      }

      NewChunkHolder.GenericDataLoadTaskCallback ret = new NewChunkHolder.EntityDataLoadTaskCallback(consumer, this);
      if (this.entityDataLoadTask == null) {
         this.entityDataLoadTask = new ChunkLoadTask.EntityDataLoadTask(
            this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL)
         );
         this.entityDataLoadTask.addCallback(this::completeEntityLoad);
         this.entityDataLoadTaskWaiters = new ArrayList<>();
      }

      this.entityDataLoadTaskWaiters.add(ret);
      if (this.entityDataLoadTask.schedule(true)) {
         ret.schedule = this.entityDataLoadTask;
      }

      this.checkUnload();
      return ret;
   }

   public ChunkLoadTask.PoiDataLoadTask getPoiDataLoadTask() {
      return this.poiDataLoadTask;
   }

   public boolean isPoiChunkLoaded() {
      return this.poiChunk != null;
   }

   private void completePoiLoad(GenericDataLoadTask.TaskResult<PoiChunk, Throwable> result) {
      ChunkLoadTask.PoiDataLoadTask poiDataLoadTask = null;
      boolean schedulePoiTask = false;
      ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

      List<NewChunkHolder.GenericDataLoadTaskCallback> completeWaiters;
      try {
         List<NewChunkHolder.GenericDataLoadTaskCallback> waiters = this.poiDataLoadTaskWaiters;
         this.poiDataLoadTask = null;
         if (result != null) {
            this.poiDataLoadTaskWaiters = null;
            this.poiChunk = result.left();
            if (result.right() != null) {
               LOGGER.error("Unhandled poi load exception, poi data will be lost: ", result.right());
            }

            for (NewChunkHolder.GenericDataLoadTaskCallback callback : waiters) {
               callback.markCompleted();
            }

            completeWaiters = waiters;
         } else {
            completeWaiters = null;
            if (waiters.isEmpty()) {
               this.poiDataLoadTaskWaiters = null;
            } else {
               poiDataLoadTask = this.poiDataLoadTask = new ChunkLoadTask.PoiDataLoadTask(
                  this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL)
               );
               poiDataLoadTask.addCallback(this::completePoiLoad);

               for (NewChunkHolder.GenericDataLoadTaskCallback callback : waiters) {
                  schedulePoiTask |= poiDataLoadTask.schedule(true);
               }
            }
         }
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }

      if (schedulePoiTask) {
         poiDataLoadTask.scheduleNow();
      }

      if (completeWaiters != null) {
         for (NewChunkHolder.GenericDataLoadTaskCallback callback : completeWaiters) {
            callback.acceptCompleted(result);
         }
      }

      schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

      try {
         this.checkUnload();
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }
   }

   public NewChunkHolder.GenericDataLoadTaskCallback getOrLoadPoiData(Consumer<GenericDataLoadTask.TaskResult<PoiChunk, Throwable>> consumer) {
      if (this.isPoiChunkLoaded()) {
         throw new IllegalStateException("Cannot load poi data, it is already loaded");
      }

      if (!this.scheduler.schedulingLockArea.isHeldByCurrentThread(this.chunkX, this.chunkZ)) {
         throw new IllegalStateException("Must hold scheduling lock");
      }

      NewChunkHolder.GenericDataLoadTaskCallback ret = new NewChunkHolder.PoiDataLoadTaskCallback(consumer, this);
      if (this.poiDataLoadTask == null) {
         this.poiDataLoadTask = new ChunkLoadTask.PoiDataLoadTask(
            this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL)
         );
         this.poiDataLoadTask.addCallback(this::completePoiLoad);
         this.poiDataLoadTaskWaiters = new ArrayList<>();
      }

      this.poiDataLoadTaskWaiters.add(ret);
      if (this.poiDataLoadTask.schedule(true)) {
         ret.schedule = this.poiDataLoadTask;
      }

      this.checkUnload();
      return ret;
   }

   public NewChunkHolder.ChunkCompletion getLastChunkCompletion() {
      return this.lastChunkCompletion;
   }

   public ChunkAccess getChunkIfPresentUnchecked(ChunkStatus status) {
      NewChunkHolder.ChunkCompletion completion = (NewChunkHolder.ChunkCompletion)CHUNK_COMPLETION_ARRAY_HANDLE.getVolatile(
         (NewChunkHolder.ChunkCompletion[])this.chunkCompletions, (int)status.getIndex()
      );
      return completion == null ? null : completion.chunk;
   }

   public ChunkAccess getChunkIfPresent(ChunkStatus status) {
      ChunkStatus maxStatus = ChunkLevel.generationStatus(this.getTicketLevel());
      return maxStatus != null && !status.isAfter(maxStatus) ? this.getChunkIfPresentUnchecked(status) : null;
   }

   public void replaceProtoChunk(ImposterProtoChunk imposterProtoChunk) {
      int i = 0;

      for (int max = ChunkStatus.FULL.getIndex(); i < max; i++) {
         CHUNK_COMPLETION_ARRAY_HANDLE.setVolatile(
            (NewChunkHolder.ChunkCompletion[])this.chunkCompletions,
            (int)i,
            (NewChunkHolder.ChunkCompletion)(new NewChunkHolder.ChunkCompletion(imposterProtoChunk, ALL_STATUSES[i]))
         );
      }
   }

   public void addGenerationBlockingNeighbour(NewChunkHolder neighbour) {
      this.neighboursBlockingGenTask.add(neighbour);
   }

   public void addWaitingNeighbour(NewChunkHolder neighbour, ChunkStatus requiredStatus) {
      boolean wasEmpty = this.neighboursWaitingForUs.isEmpty();
      this.neighboursWaitingForUs.put(neighbour, requiredStatus);
      if (wasEmpty) {
         this.checkUnload();
      }
   }

   public Priority getEffectivePriority(Priority dfl) {
      Priority neighbour = this.neighbourRequestedPriority;
      Priority us = this.priority;
      if (neighbour == null) {
         return us == null ? dfl : us;
      } else {
         return us == null ? neighbour : Priority.max(us, neighbour);
      }
   }

   private void recalculateNeighbourRequestedPriority() {
      if (this.neighboursWaitingForUs.isEmpty()) {
         this.neighbourRequestedPriority = null;
      } else {
         Priority max = null;

         for (NewChunkHolder holder : this.neighboursWaitingForUs.keySet()) {
            Priority neighbourPriority = holder.getEffectivePriority(null);
            if (neighbourPriority != null && (max == null || neighbourPriority.isHigherPriority(max))) {
               max = neighbourPriority;
            }
         }

         Priority current = this.getEffectivePriority(Priority.NORMAL);
         this.neighbourRequestedPriority = max;
         Priority next = this.getEffectivePriority(Priority.NORMAL);
         if (current != next) {
            if (this.generationTask != null) {
               this.generationTask.setPriority(next);
            }

            this.recalculateNeighbourPriorities();
         }
      }
   }

   public void recalculateNeighbourPriorities() {
      for (NewChunkHolder holder : this.neighboursBlockingGenTask) {
         holder.recalculateNeighbourRequestedPriority();
      }
   }

   public void raisePriority(Priority priority) {
      if (this.priority == null || !this.priority.isHigherOrEqualPriority(priority)) {
         this.setPriority(priority);
      }
   }

   private void lockPriority() {
      this.priority = null;
      this.priorityLocked = true;
   }

   public void setPriority(Priority priority) {
      if (!this.priorityLocked) {
         Priority old = this.getEffectivePriority(null);
         this.priority = priority;
         Priority newPriority = this.getEffectivePriority(Priority.NORMAL);
         if (old != newPriority && this.generationTask != null) {
            this.generationTask.setPriority(newPriority);
         }

         this.recalculateNeighbourPriorities();
      }
   }

   public void lowerPriority(Priority priority) {
      if (this.priority == null || !this.priority.isLowerOrEqualPriority(priority)) {
         this.setPriority(priority);
      }
   }

   public void failedLightUpdate() {
      this.failedLightUpdate = true;
   }

   public boolean hasFailedGeneration() {
      return this.genTaskException != null;
   }

   public int getTicketLevel() {
      return this.currentTicketLevel;
   }

   public NewChunkHolder(ServerLevel world, int chunkX, int chunkZ, ChunkTaskScheduler scheduler) {
      this.world = world;
      this.chunkX = chunkX;
      this.chunkZ = chunkZ;
      this.scheduler = scheduler;
      this.vanillaChunkHolder = new ChunkHolder(
         new ChunkPos(chunkX, chunkZ), ChunkHolderManager.MAX_TICKET_LEVEL, world, world.getLightEngine(), null, world.getChunkSource().chunkMap
      );
      this.vanillaChunkHolder.moonrise$setRealChunkHolder(this);
      this.holderData = this.world.moonrise$requestChunkData(CoordinateUtils.getChunkKey(chunkX, chunkZ));
   }

   public ChunkAccess getCurrentChunk() {
      return this.currentChunk;
   }

   int getCurrentTicketLevel() {
      return this.currentTicketLevel;
   }

   void updateTicketLevel(int toLevel) {
      this.currentTicketLevel = toLevel;
   }

   public void addNeighbourUsingChunk() {
      int now = ++this.totalNeighboursUsingThisChunk;
      if (now == 1) {
         this.checkUnload();
      }
   }

   public void removeNeighbourUsingChunk() {
      int now = --this.totalNeighboursUsingThisChunk;
      if (now == 0) {
         this.checkUnload();
      }

      if (now < 0) {
         throw new IllegalStateException("Neighbours using this chunk cannot be negative");
      }
   }

   public final String isSafeToUnload() {
      if (this.oldTicketLevel <= ChunkHolderManager.MAX_TICKET_LEVEL) {
         return "ticket_level";
      } else if (this.totalNeighboursUsingThisChunk != 0) {
         return "neighbours_generating";
      } else if (!this.neighboursWaitingForUs.isEmpty()) {
         return "neighbours_waiting";
      } else if (this.getChunkStatus() != FullChunkStatus.INACCESSIBLE) {
         return "fullchunkstatus";
      } else if (this.generationTask != null) {
         return "generating";
      } else if (this.requestedGenStatus != null) {
         return "requested_generation";
      } else if (this.entityDataLoadTask != null) {
         return "entity_data_requested";
      } else if (this.poiDataLoadTask != null) {
         return "poi_data_requested";
      } else if (this.entityDataUnload != null) {
         return "entity_serialization";
      } else if (this.poiDataUnload != null) {
         return "poi_serialization";
      } else {
         return this.chunkDataUnload != null ? "chunk_serialization" : null;
      }
   }

   void onUnload() {
      this.unloaded = true;
      this.world.moonrise$releaseChunkData(CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ));
   }

   void removeFromUnloadQueue() {
      this.inUnloadQueue = false;
   }

   private void checkUnload() {
      if (!this.unloaded) {
         if (this.isSafeToUnload() == null) {
            if (!this.inUnloadQueue) {
               this.inUnloadQueue = true;
               this.scheduler.chunkHolderManager.unloadQueue.addChunk(this.chunkX, this.chunkZ);
            }
         } else if (this.inUnloadQueue) {
            this.inUnloadQueue = false;
            this.scheduler.chunkHolderManager.unloadQueue.removeChunk(this.chunkX, this.chunkZ);
         }
      }
   }

   public NewChunkHolder.UnloadTask getUnloadTask(MoonriseRegionFileIO.RegionFileType type) {
      switch (type) {
         case CHUNK_DATA:
            return this.chunkDataUnload;
         case ENTITY_DATA:
            return this.entityDataUnload;
         case POI_DATA:
            return this.poiDataUnload;
         default:
            throw new IllegalStateException("Unknown regionfile type " + type);
      }
   }

   private void asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType type, Completable<CompoundTag> writeCompletable) {
      NewChunkHolder.UnloadTask task = this.getUnloadTask(type);
      if (writeCompletable == null) {
         task.completable().complete(null);
      } else {
         writeCompletable.whenComplete((write, thr) -> task.completable().complete(write));
      }
   }

   NewChunkHolder.UnloadState unloadStage1() {
      ChunkAccess chunk = this.currentChunk;
      ChunkEntitySlices entityChunk = this.entityChunk;
      PoiChunk poiChunk = this.poiChunk;
      this.currentChunk = null;
      this.currentGenStatus = null;

      for (int i = 0; i < this.chunkCompletions.length; i++) {
         CHUNK_COMPLETION_ARRAY_HANDLE.setRelease(
            (NewChunkHolder.ChunkCompletion[])this.chunkCompletions, (int)i, (NewChunkHolder.ChunkCompletion)((NewChunkHolder.ChunkCompletion)null)
         );
      }

      this.lastChunkCompletion = null;
      this.entityChunk = null;
      this.pendingEntityChunk = null;
      this.poiChunk = null;
      this.priorityLocked = false;
      if (chunk != null) {
         LazyRunnable toRun = new LazyRunnable();
         this.chunkDataUnload = new NewChunkHolder.UnloadTask(new CallbackCompletable<>(), this.scheduler.saveExecutor.createTask(toRun), toRun);
      }

      if (poiChunk != null) {
         this.poiDataUnload = new NewChunkHolder.UnloadTask(new CallbackCompletable<>(), null, null);
      }

      if (entityChunk != null) {
         this.entityDataUnload = new NewChunkHolder.UnloadTask(new CallbackCompletable<>(), null, null);
      }

      return this.unloadState = chunk == null && entityChunk == null && poiChunk == null
         ? null
         : new NewChunkHolder.UnloadState(this, chunk, entityChunk, poiChunk);
   }

   void unloadStage2(NewChunkHolder.UnloadState state) {
      this.unloadState = null;
      ChunkAccess chunk = state.chunk();
      ChunkEntitySlices entityChunk = state.entityChunk();
      PoiChunk poiChunk = state.poiChunk();
      boolean shouldLevelChunkNotSave = PlatformHooks.get().forceNoSave(chunk);
      if (chunk != null) {
         if (chunk instanceof LevelChunk levelChunk) {
            levelChunk.setLoaded(false);
            PlatformHooks.get().chunkUnloadFromWorld(levelChunk);
         }

         Completable<CompoundTag>[] chunkWrite = new Completable[1];
         if (!shouldLevelChunkNotSave) {
            this.saveChunk(chunk, true, chunkWrite);
         }

         if (chunk instanceof LevelChunk levelChunk) {
            this.world.unload(levelChunk);
         }

         this.asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, chunkWrite[0]);
      }

      if (entityChunk != null) {
         Completable<CompoundTag>[] entityWrite = new Completable[1];
         this.saveEntities(entityChunk, true, entityWrite);
         if (entityChunk.unload()) {
            ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

            try {
               entityChunk.setTransient(true);
               this.entityChunk = entityChunk;
            } finally {
               this.scheduler.schedulingLockArea.unlock(schedulingLock);
            }
         } else {
            this.world.moonrise$getEntityLookup().entitySectionUnload(this.chunkX, this.chunkZ);
         }

         this.asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, entityWrite[0]);
      }

      if (poiChunk != null) {
         Completable<CompoundTag>[] poiWrite = new Completable[1];
         if (poiChunk.isDirty() && !shouldLevelChunkNotSave) {
            this.savePOI(poiChunk, true, poiWrite);
         }

         if (poiChunk.isLoaded()) {
            this.world.getPoiManager().moonrise$onUnload(CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ));
         }

         this.asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType.POI_DATA, poiWrite[0]);
      }
   }

   boolean unloadStage3() {
      this.chunkDataUnload = null;
      this.poiDataUnload = null;
      this.entityDataUnload = null;
      return this.entityChunk == null && this.poiChunk == null && this.currentChunk == null ? this.isSafeToUnload() == null : false;
   }

   private void cancelGenTask() {
      if (this.generationTask != null) {
         this.generationTask.cancel();
      } else if (!this.neighboursBlockingGenTask.isEmpty()) {
         for (NewChunkHolder neighbour : this.neighboursBlockingGenTask) {
            if (neighbour.neighboursWaitingForUs.remove(this) == null) {
               throw new IllegalStateException("Corrupt state");
            }

            if (neighbour.neighboursWaitingForUs.isEmpty()) {
               neighbour.checkUnload();
            }
         }

         this.neighboursBlockingGenTask.clear();
         this.checkUnload();
      }
   }

   public void processTicketLevelUpdate(List<ChunkProgressionTask> scheduledTasks, List<NewChunkHolder> changedLoadStatus) {
      int oldLevel = this.oldTicketLevel;
      int newLevel = this.currentTicketLevel;
      if (oldLevel != newLevel) {
         this.oldTicketLevel = newLevel;
         FullChunkStatus oldState = ChunkLevel.fullStatus(oldLevel);
         FullChunkStatus newState = ChunkLevel.fullStatus(newLevel);
         boolean oldUnloaded = oldLevel > ChunkHolderManager.MAX_TICKET_LEVEL;
         boolean newUnloaded = newLevel > ChunkHolderManager.MAX_TICKET_LEVEL;
         ChunkStatus maxGenerationStatusOld = ChunkLevel.generationStatus(oldLevel);
         ChunkStatus maxGenerationStatusNew = ChunkLevel.generationStatus(newLevel);
         if (this.requestedGenStatus != null && !newState.isOrAfterFull && newLevel > oldLevel) {
            if (newUnloaded) {
               this.requestedGenStatus = null;
               this.cancelGenTask();
            } else {
               ChunkStatus toCancel = maxGenerationStatusNew.moonrise$getNextStatus();
               ChunkStatus currentRequestedStatus = this.requestedGenStatus;
               if (currentRequestedStatus.isOrAfter(toCancel)) {
                  if (this.currentGenStatus != null && this.currentGenStatus.isOrAfter(maxGenerationStatusNew)) {
                     this.requestedGenStatus = null;
                     this.cancelGenTask();
                  } else {
                     this.requestedGenStatus = maxGenerationStatusNew;
                     if (this.generationTaskStatus != null && this.generationTaskStatus.isOrAfter(toCancel)) {
                        throw new IllegalStateException("?????");
                     }
                  }
               }
            }
         }

         if (oldState != newState) {
            if (newState.isOrAfter(oldState)) {
               if (!oldState.isOrAfterFull && newState.isOrAfterFull && this.currentGenStatus != ChunkStatus.FULL) {
                  if (this.requestedGenStatus != null) {
                     this.requestedGenStatus = ChunkStatus.FULL;
                  } else {
                     this.scheduler.schedule(this.chunkX, this.chunkZ, ChunkStatus.FULL, this, scheduledTasks);
                  }
               }
            } else {
               if (!newState.isOrAfterEntityTicking && oldState.isOrAfterEntityTicking) {
                  this.completeFullStatusConsumers(FullChunkStatus.ENTITY_TICKING, null);
               }

               if (!newState.isOrAfterBlockTicking && oldState.isOrAfterBlockTicking) {
                  this.completeFullStatusConsumers(FullChunkStatus.BLOCK_TICKING, null);
               }

               if (!newState.isOrAfterFull && oldState.isOrAfterFull) {
                  this.completeFullStatusConsumers(FullChunkStatus.FULL, null);
               }
            }

            if (this.updatePendingStatus()) {
               changedLoadStatus.add(this);
            }
         }

         if (oldUnloaded != newUnloaded) {
            this.checkUnload();
         }

         PlatformHooks.get().onChunkHolderTicketChange(this.world, this.vanillaChunkHolder, oldLevel, newLevel);
      }
   }

   private static int getFullNeighbourIndex(int relativeX, int relativeZ) {
      return relativeX + relativeZ * 5 + 12;
   }

   public final boolean isNeighbourFullLoaded(int relativeX, int relativeZ) {
      return (this.fullNeighbourChunksLoadedBitset & 1L << getFullNeighbourIndex(relativeX, relativeZ)) != 0L;
   }

   public final boolean setNeighbourFullLoaded(int relativeX, int relativeZ) {
      int index = getFullNeighbourIndex(relativeX, relativeZ);
      this.fullNeighbourChunksLoadedBitset |= 1L << index;
      return this.updatePendingStatus();
   }

   public final boolean setNeighbourFullUnloaded(int relativeX, int relativeZ) {
      int index = getFullNeighbourIndex(relativeX, relativeZ);
      this.fullNeighbourChunksLoadedBitset &= ~(1L << index);
      return this.updatePendingStatus();
   }

   private static long getLoadedMask(int radius) {
      long mask = 0L;

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            mask |= 1L << getFullNeighbourIndex(dx, dz);
         }
      }

      return mask;
   }

   public FullChunkStatus getChunkStatus() {
      return this.currentFullChunkStatus;
   }

   public boolean isEntityTickingReady() {
      return this.getChunkStatus().isOrAfterEntityTicking;
   }

   public boolean isTickingReady() {
      return this.getChunkStatus().isOrAfterBlockTicking;
   }

   public boolean isFullChunkReady() {
      return this.getChunkStatus().isOrAfterFull;
   }

   private static FullChunkStatus getStatusForBitset(long bitset) {
      if ((bitset & CHUNK_LOADED_MASK_RAD2) == CHUNK_LOADED_MASK_RAD2) {
         return FullChunkStatus.ENTITY_TICKING;
      } else if ((bitset & CHUNK_LOADED_MASK_RAD1) == CHUNK_LOADED_MASK_RAD1) {
         return FullChunkStatus.BLOCK_TICKING;
      } else {
         return (bitset & CHUNK_LOADED_MASK_RAD0) == CHUNK_LOADED_MASK_RAD0 ? FullChunkStatus.FULL : FullChunkStatus.INACCESSIBLE;
      }
   }

   private boolean updatePendingStatus() {
      FullChunkStatus byTicketLevel = ChunkLevel.fullStatus(this.oldTicketLevel);
      FullChunkStatus pending = getStatusForBitset(this.fullNeighbourChunksLoadedBitset);
      if (pending == FullChunkStatus.INACCESSIBLE && byTicketLevel.isOrAfterFull && this.currentGenStatus == ChunkStatus.FULL) {
         pending = FullChunkStatus.FULL;
      }

      if (pending.isOrAfter(byTicketLevel)) {
         pending = byTicketLevel;
      }

      if (this.pendingFullChunkStatus == pending) {
         return false;
      }

      this.pendingFullChunkStatus = pending;
      return true;
   }

   private void onFullChunkLoadChange(boolean loaded, List<NewChunkHolder> changedFullStatus) {
      ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ, 2);

      try {
         for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
               NewChunkHolder holder = (dx | dz) == 0 ? this : this.scheduler.chunkHolderManager.getChunkHolder(dx + this.chunkX, dz + this.chunkZ);
               if (loaded) {
                  if (holder.setNeighbourFullLoaded(-dx, -dz)) {
                     changedFullStatus.add(holder);
                  }
               } else if (holder != null && holder.setNeighbourFullUnloaded(-dx, -dz)) {
                  changedFullStatus.add(holder);
               }
            }
         }
      } finally {
         this.scheduler.schedulingLockArea.unlock(schedulingLock);
      }
   }

   private void changeEntityChunkStatus(FullChunkStatus toStatus) {
      this.world.moonrise$getEntityLookup().chunkStatusChange(this.chunkX, this.chunkZ, toStatus);
   }

   private void updateCurrentState(LevelChunk levelChunk, FullChunkStatus to) {
      this.currentFullChunkStatus = to;
      levelChunk.chunkFullStatus = to;
   }

   public boolean handleFullStatusChange(List<NewChunkHolder> changedFullStatus) {
      TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot update full status thread off-main");
      boolean ret = false;
      if (this.processingFullStatus) {
         return ret;
      }

      this.processingFullStatus = true;

      try {
         while (true) {
            FullChunkStatus pending = this.pendingFullChunkStatus;
            FullChunkStatus current = this.currentFullChunkStatus;
            if (pending == current) {
               if (pending == FullChunkStatus.INACCESSIBLE) {
                  ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);

                  try {
                     this.checkUnload();
                  } finally {
                     this.scheduler.schedulingLockArea.unlock(schedulingLock);
                  }
               }

               return ret;
            }

            ret = true;
            LevelChunk chunk = (LevelChunk)this.currentChunk;
            if (pending.isOrAfter(current)) {
               if (!current.isOrAfterFull && pending.isOrAfterFull) {
                  this.updateCurrentState(chunk, FullChunkStatus.FULL);
                  PlatformHooks.get().onChunkPreBorder(chunk, this.vanillaChunkHolder);
                  this.scheduler.chunkHolderManager.ensureInAutosave(this);
                  this.changeEntityChunkStatus(FullChunkStatus.FULL);
                  PlatformHooks.get().onChunkBorder(chunk, this.vanillaChunkHolder);
                  this.onFullChunkLoadChange(true, changedFullStatus);
                  this.completeFullStatusConsumers(FullChunkStatus.FULL, chunk);
               }

               if (!current.isOrAfterBlockTicking && pending.isOrAfterBlockTicking) {
                  this.updateCurrentState(chunk, FullChunkStatus.BLOCK_TICKING);
                  this.changeEntityChunkStatus(FullChunkStatus.BLOCK_TICKING);
                  PlatformHooks.get().onChunkTicking(chunk, this.vanillaChunkHolder);
                  this.completeFullStatusConsumers(FullChunkStatus.BLOCK_TICKING, chunk);
               }

               if (!current.isOrAfterEntityTicking && pending.isOrAfterEntityTicking) {
                  this.updateCurrentState(chunk, FullChunkStatus.ENTITY_TICKING);
                  this.changeEntityChunkStatus(FullChunkStatus.ENTITY_TICKING);
                  PlatformHooks.get().onChunkEntityTicking(chunk, this.vanillaChunkHolder);
                  this.completeFullStatusConsumers(FullChunkStatus.ENTITY_TICKING, chunk);
               }
            } else {
               if (current.isOrAfterEntityTicking && !pending.isOrAfterEntityTicking) {
                  this.changeEntityChunkStatus(FullChunkStatus.BLOCK_TICKING);
                  PlatformHooks.get().onChunkNotEntityTicking(chunk, this.vanillaChunkHolder);
                  this.updateCurrentState(chunk, FullChunkStatus.BLOCK_TICKING);
               }

               if (current.isOrAfterBlockTicking && !pending.isOrAfterBlockTicking) {
                  this.changeEntityChunkStatus(FullChunkStatus.FULL);
                  PlatformHooks.get().onChunkNotTicking(chunk, this.vanillaChunkHolder);
                  this.updateCurrentState(chunk, FullChunkStatus.FULL);
               }

               if (current.isOrAfterFull && !pending.isOrAfterFull) {
                  this.onFullChunkLoadChange(false, changedFullStatus);
                  this.changeEntityChunkStatus(FullChunkStatus.INACCESSIBLE);
                  PlatformHooks.get().onChunkNotBorder(chunk, this.vanillaChunkHolder);
                  PlatformHooks.get().onChunkPostNotBorder(chunk, this.vanillaChunkHolder);
                  this.updateCurrentState(chunk, FullChunkStatus.INACCESSIBLE);
               }
            }
         }
      } finally {
         this.processingFullStatus = false;
      }
   }

   boolean upgradeGenTarget(ChunkStatus toStatus) {
      if (toStatus == null) {
         throw new NullPointerException("toStatus cannot be null");
      }

      if (this.requestedGenStatus == null && this.generationTask == null) {
         return false;
      }

      if (this.requestedGenStatus == null || !this.requestedGenStatus.isOrAfter(toStatus)) {
         this.requestedGenStatus = toStatus;
      }

      return true;
   }

   public void setGenerationTarget(ChunkStatus toStatus) {
      this.requestedGenStatus = toStatus;
   }

   public boolean hasGenerationTask() {
      return this.generationTask != null;
   }

   public ChunkStatus getCurrentGenStatus() {
      return this.currentGenStatus;
   }

   public ChunkStatus getRequestedGenStatus() {
      return this.requestedGenStatus;
   }

   void addStatusConsumer(ChunkStatus status, Consumer<ChunkAccess> consumer) {
      this.statusWaiters.computeIfAbsent(status, keyInMap -> new ArrayList<>(4)).add(consumer);
   }

   private void completeStatusConsumers(ChunkStatus status, ChunkAccess chunk) {
      do {
         this.completeStatusConsumers0(status, chunk);
      } while (chunk == null && status != (status = status.moonrise$getNextStatus()));
   }

   private void completeStatusConsumers0(ChunkStatus status, ChunkAccess chunk) {
      List<Consumer<ChunkAccess>> consumers = this.statusWaiters.remove(status);
      if (consumers != null) {
         this.scheduler.scheduleChunkTask(this.chunkX, this.chunkZ, () -> {
            for (Consumer<ChunkAccess> consumer : consumers) {
               try {
                  consumer.accept(chunk);
               } catch (Throwable thr) {
                  LOGGER.error("Failed to process chunk status callback", thr);
               }
            }
         }, Priority.HIGHEST);
      }
   }

   void addFullStatusConsumer(FullChunkStatus status, Consumer<LevelChunk> consumer) {
      this.fullStatusWaiters.computeIfAbsent(status, keyInMap -> new ArrayList<>(4)).add(consumer);
   }

   private void completeFullStatusConsumers(FullChunkStatus status, LevelChunk chunk) {
      List<Consumer<LevelChunk>> consumers = this.fullStatusWaiters.remove(status);
      if (consumers != null) {
         this.scheduler.scheduleChunkTask(this.chunkX, this.chunkZ, () -> {
            for (Consumer<LevelChunk> consumer : consumers) {
               try {
                  consumer.accept(chunk);
               } catch (Throwable thr) {
                  LOGGER.error("Failed to process chunk status callback", thr);
               }
            }
         }, Priority.HIGHEST);
      }
   }

   private void onChunkGenComplete(ChunkAccess newChunk, ChunkStatus newStatus, List<ChunkProgressionTask> scheduleList, List<NewChunkHolder> changedLoadStatus) {
      if (!this.neighboursBlockingGenTask.isEmpty()) {
         throw new IllegalStateException("Cannot have neighbours blocking this gen task");
      }

      if (newChunk != null || this.requestedGenStatus == null || !this.requestedGenStatus.isOrAfter(newStatus)) {
         this.completeStatusConsumers(newStatus, newChunk);
      }

      this.generationTask = null;
      this.generationTaskStatus = null;
      if (newChunk == null) {
         ChunkStatus requestedGenStatus = this.requestedGenStatus;
         this.requestedGenStatus = null;
         if (requestedGenStatus != null) {
            if (!this.neighboursWaitingForUs.isEmpty()) {
               Iterator<Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus>> iterator = this.neighboursWaitingForUs
                  .reference2ObjectEntrySet()
                  .fastIterator();

               while (iterator.hasNext()) {
                  Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry = iterator.next();
                  NewChunkHolder chunkHolder = entry.getKey();
                  ChunkStatus toStatus = entry.getValue();
                  if (!requestedGenStatus.isOrAfter(toStatus)) {
                     if (!chunkHolder.neighboursBlockingGenTask.remove(this)) {
                        throw new IllegalStateException("Corrupt state");
                     }

                     if (chunkHolder.neighboursBlockingGenTask.isEmpty()) {
                        chunkHolder.checkUnload();
                     }

                     iterator.remove();
                  }
               }
            }

            this.scheduler.schedule(this.chunkX, this.chunkZ, requestedGenStatus, this, scheduleList);
         } else {
            if (!this.neighboursWaitingForUs.isEmpty()) {
               for (NewChunkHolder chunkHolder : this.neighboursWaitingForUs.keySet()) {
                  if (!chunkHolder.neighboursBlockingGenTask.remove(this)) {
                     throw new IllegalStateException("Corrupt state");
                  }

                  if (chunkHolder.neighboursBlockingGenTask.isEmpty()) {
                     chunkHolder.checkUnload();
                  }
               }

               this.neighboursWaitingForUs.clear();
            }

            this.setPriority(null);
            this.checkUnload();
         }
      } else {
         this.currentChunk = newChunk;
         this.currentGenStatus = newStatus;
         NewChunkHolder.ChunkCompletion completion = new NewChunkHolder.ChunkCompletion(newChunk, newStatus);
         CHUNK_COMPLETION_ARRAY_HANDLE.setVolatile(
            (NewChunkHolder.ChunkCompletion[])this.chunkCompletions, (int)newStatus.getIndex(), (NewChunkHolder.ChunkCompletion)completion
         );
         this.lastChunkCompletion = completion;
         ChunkStatus requestedGenStatus = this.requestedGenStatus;
         List<NewChunkHolder> needsScheduling = null;
         boolean recalculatePriority = false;
         Iterator<Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus>> iterator = this.neighboursWaitingForUs.reference2ObjectEntrySet().fastIterator();

         while (iterator.hasNext()) {
            Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry = iterator.next();
            NewChunkHolder neighbour = entry.getKey();
            ChunkStatus requiredStatus = entry.getValue();
            if (!newStatus.isOrAfter(requiredStatus)) {
               if (requestedGenStatus == null || !requestedGenStatus.isOrAfter(requiredStatus)) {
                  if (!neighbour.neighboursBlockingGenTask.remove(this)) {
                     throw new IllegalStateException("Neighbour is not waiting for us?");
                  }

                  if (neighbour.neighboursBlockingGenTask.isEmpty()) {
                     neighbour.checkUnload();
                  }

                  iterator.remove();
               }
            } else {
               recalculatePriority = true;
               if (!neighbour.neighboursBlockingGenTask.remove(this)) {
                  throw new IllegalStateException("Neighbour is not waiting for us?");
               }

               if (neighbour.neighboursBlockingGenTask.isEmpty()) {
                  if (neighbour.requestedGenStatus != null) {
                     if (needsScheduling == null) {
                        needsScheduling = new ArrayList<>();
                     }

                     needsScheduling.add(neighbour);
                  } else {
                     neighbour.checkUnload();
                  }
               }

               iterator.remove();
            }
         }

         if (newStatus == ChunkStatus.FULL) {
            this.lockPriority();
            if (this.updatePendingStatus()) {
               changedLoadStatus.add(this);
            }
         }

         if (recalculatePriority) {
            this.recalculateNeighbourRequestedPriority();
         }

         if (requestedGenStatus != null && !newStatus.isOrAfter(requestedGenStatus)) {
            this.scheduleNeighbours(needsScheduling, scheduleList);
            this.scheduler.schedule(this.chunkX, this.chunkZ, requestedGenStatus, this, scheduleList);
         } else {
            if (requestedGenStatus != null) {
               this.requestedGenStatus = null;
            }

            this.setPriority(null);
            this.checkUnload();
            this.scheduleNeighbours(needsScheduling, scheduleList);
         }
      }
   }

   private void scheduleNeighbours(List<NewChunkHolder> needsScheduling, List<ChunkProgressionTask> scheduleList) {
      if (needsScheduling != null) {
         int i = 0;

         for (int len = needsScheduling.size(); i < len; i++) {
            NewChunkHolder neighbour = needsScheduling.get(i);
            this.scheduler.schedule(neighbour.chunkX, neighbour.chunkZ, neighbour.requestedGenStatus, neighbour, scheduleList);
         }
      }
   }

   public void setGenerationTask(ChunkProgressionTask generationTask, ChunkStatus taskStatus, List<NewChunkHolder> neighbours) {
      if (this.generationTask == null && (this.currentGenStatus == null || !this.currentGenStatus.isOrAfter(taskStatus))) {
         if (this.requestedGenStatus != null && this.requestedGenStatus.isOrAfter(taskStatus)) {
            this.generationTask = generationTask;
            this.generationTaskStatus = taskStatus;
            int i = 0;

            for (int len = neighbours.size(); i < len; i++) {
               neighbours.get(i).addNeighbourUsingChunk();
            }

            this.checkUnload();
            generationTask.onComplete(
               (access, thr) -> {
                  if (generationTask != this.generationTask) {
                     throw new IllegalStateException(
                        "Cannot complete generation task '" + generationTask + "' because we are waiting on '" + this.generationTask + "' instead!"
                     );
                  }

                  if (thr != null) {
                     if (this.genTaskException != null) {
                        LOGGER.warn("Ignoring exception for " + this.toString(), thr);
                     } else {
                        this.genTaskException = thr;
                        this.failedGenStatus = taskStatus;
                        this.genTaskFailedThread = Thread.currentThread();
                        this.scheduler
                           .unrecoverableChunkSystemFailure(
                              this.chunkX,
                              this.chunkZ,
                              Map.of(
                                 "Generation task",
                                 ChunkTaskScheduler.stringIfNull(generationTask),
                                 "Task to status",
                                 ChunkTaskScheduler.stringIfNull(taskStatus)
                              ),
                              thr
                           );
                     }
                  } else {
                     List<ChunkProgressionTask> tasks = ChunkHolderManager.getCurrentTicketUpdateScheduling();
                     boolean scheduleTasks;
                     if (tasks == null) {
                        scheduleTasks = true;
                        tasks = new ArrayList<>();
                     } else {
                        scheduleTasks = false;
                     }

                     List<NewChunkHolder> changedLoadStatus = new ArrayList<>();
                     ReentrantAreaLock.Node schedulingLock = this.scheduler
                        .schedulingLockArea
                        .lock(this.chunkX, this.chunkZ, 2 * ChunkTaskScheduler.getMaxAccessRadius());

                     try {
                        int ixx = 0;

                        for (int lenxx = neighbours.size(); ixx < lenxx; ixx++) {
                           neighbours.get(ixx).removeNeighbourUsingChunk();
                        }

                        this.onChunkGenComplete(access, taskStatus, tasks, changedLoadStatus);
                     } finally {
                        this.scheduler.schedulingLockArea.unlock(schedulingLock);
                     }

                     this.scheduler.chunkHolderManager.addChangedStatuses(changedLoadStatus);
                     if (scheduleTasks) {
                        int ix = 0;

                        for (int lenx = tasks.size(); ix < lenx; ix++) {
                           tasks.get(ix).schedule();
                        }
                     }
                  }
               }
            );
         } else {
            throw new IllegalStateException("Cannot schedule generation task when not requested");
         }
      } else {
         throw new IllegalStateException("Currently generating or provided task is trying to generate to a level we are already at!");
      }
   }

   public PoiChunk getPoiChunk() {
      return this.poiChunk;
   }

   public ChunkEntitySlices getEntityChunk() {
      return this.entityChunk;
   }

   public NewChunkHolder.SaveStat save(boolean shutdown) {
      TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot save data off-main");
      ChunkAccess chunk = this.getCurrentChunk();
      PoiChunk poi = this.getPoiChunk();
      ChunkEntitySlices entities = this.getEntityChunk();
      boolean executedUnloadTask = false;
      boolean[] executedUnloadTasks = new boolean[REGION_FILE_TYPES.length];
      if (shutdown) {
         if (this.unloadState != null) {
            chunk = this.unloadState.chunk();
            poi = this.unloadState.poiChunk();
            entities = this.unloadState.entityChunk();
         }

         for (MoonriseRegionFileIO.RegionFileType regionFileType : REGION_FILE_TYPES) {
            NewChunkHolder.UnloadTask unloadTask = this.getUnloadTask(regionFileType);
            if (unloadTask != null) {
               PrioritisedExecutor.PrioritisedTask task = unloadTask.task();
               if (task != null && task.isQueued()) {
                  boolean executed = task.execute();
                  executedUnloadTask |= executed;
                  executedUnloadTasks[regionFileType.ordinal()] = executed;
               }
            }
         }
      }

      boolean forceNoSaveChunk = PlatformHooks.get().forceNoSave(chunk);
      boolean canSaveChunk = !forceNoSaveChunk && chunk != null && (shutdown || chunk instanceof LevelChunk) && chunk.isUnsaved();
      boolean canSavePOI = !forceNoSaveChunk && poi != null && poi.isDirty();
      boolean canSaveEntities = entities != null;
      if (canSaveChunk) {
         canSaveChunk = this.saveChunk(chunk, false, null);
      }

      if (canSavePOI) {
         canSavePOI = this.savePOI(poi, false, null);
      }

      if (canSaveEntities) {
         canSaveEntities = this.saveEntities(entities, shutdown, null);
      }

      return executedUnloadTask | canSaveChunk | canSaveEntities | canSavePOI
         ? new NewChunkHolder.SaveStat(
            canSaveChunk | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.CHUNK_DATA.ordinal()],
            canSaveEntities | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.ENTITY_DATA.ordinal()],
            canSavePOI | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.POI_DATA.ordinal()]
         )
         : null;
   }

   private boolean saveChunk(ChunkAccess chunk, boolean unloading, Completable<CompoundTag>[] chunkSave) {
      if (!UniverseConfig.disableWorldDataSaving && chunk.isUnsaved()) {
         try {
            SerializableChunkData chunkData = SerializableChunkData.copyOf(this.world, chunk);
            PlatformHooks.get().chunkSyncSave(this.world, chunk, chunkData);
            chunk.tryMarkSaved();
            Completable<CompoundTag> completable = new Completable<>();
            Runnable run = () -> {
               CompoundTag data;
               try {
                  data = chunkData.write();
               } catch (Throwable thrx) {
                  LOGGER.error(
                     "Failed to save chunk data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world) + "'", thrx
                  );
                  completable.completeExceptionally(thrx);
                  return;
               }

               completable.complete(data);
            };
            PrioritisedExecutor.PrioritisedTask task;
            if (unloading) {
               this.chunkDataUnload.toRun().setRunnable(run);
               task = this.chunkDataUnload.task();
            } else {
               task = this.scheduler.saveExecutor.createTask(run);
            }

            task.queue();
            MoonriseRegionFileIO.scheduleSave(
               this.world, this.chunkX, this.chunkZ, completable, task, MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, Priority.NORMAL
            );
            if (chunkSave != null) {
               chunkSave[0] = completable;
            }
         } catch (Throwable thr) {
            LOGGER.error("Failed to save chunk data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world) + "'", thr);
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean saveEntities(ChunkEntitySlices entities, boolean unloading, Completable<CompoundTag>[] entitySave) {
      if (UniverseConfig.disableWorldDataSaving) {
         return false;
      }

      try {
         if (entities.isTransient()) {
            if (!unloading) {
               return false;
            }

            CompoundTag save = entities.save();
            if (save == null) {
               return false;
            }

            Completable<CompoundTag> mergeFrom = MoonriseRegionFileIO.loadDataAsync(
               this.world, this.chunkX, this.chunkZ, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, false, Priority.NORMAL
            );
            Completable<CompoundTag> toWrite = mergeFrom.handle(
               (onDisk, thrx) -> {
                  if (thrx != null) {
                     LOGGER.error(
                        "Cannot merge transient entities for chunk ("
                           + this.chunkX
                           + ","
                           + this.chunkZ
                           + ") in world '"
                           + WorldUtil.getWorldName(this.world)
                           + "', data on disk will be replaced",
                        thrx
                     );
                     return save;
                  } else {
                     ChunkEntitySlices.copyEntities(onDisk, save);
                     return save;
                  }
               }
            );
            MoonriseRegionFileIO.scheduleSave(
               this.world, this.chunkX, this.chunkZ, toWrite, null, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, Priority.NORMAL
            );
            this.lastEntitySaveNull = false;
            if (entitySave != null) {
               entitySave[0] = toWrite;
            }

            return true;
         }

         CompoundTag save = entities.save();
         if (save == null && this.lastEntitySaveNull) {
            return false;
         }

         MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, save, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA);
         this.lastEntitySaveNull = save == null;
         if (entitySave != null) {
            entitySave[0] = Completable.completed(save);
         }
      } catch (Throwable thr) {
         LOGGER.error("Failed to save entity data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world) + "'", thr);
      }

      return true;
   }

   private boolean savePOI(PoiChunk poi, boolean unloading, Completable<CompoundTag>[] poiSave) {
      if (UniverseConfig.disableWorldDataSaving) {
         return false;
      }

      try {
         CompoundTag save = poi.save();
         poi.setDirty(false);
         if (save == null && this.lastPoiSaveNull) {
            return false;
         }

         MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, save, MoonriseRegionFileIO.RegionFileType.POI_DATA);
         this.lastPoiSaveNull = save == null;
         if (poiSave != null) {
            poiSave[0] = Completable.completed(save);
         }
      } catch (Throwable thr) {
         LOGGER.error("Failed to save poi data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world) + "'", thr);
      }

      return true;
   }

   @Override
   public String toString() {
      NewChunkHolder.ChunkCompletion lastCompletion = this.lastChunkCompletion;
      ChunkEntitySlices entityChunk = this.entityChunk;
      FullChunkStatus pendingFullStatus = this.pendingFullChunkStatus;
      FullChunkStatus currentFullStatus = this.currentFullChunkStatus;
      return "NewChunkHolder{world="
         + WorldUtil.getWorldName(this.world)
         + ", chunkX="
         + this.chunkX
         + ", chunkZ="
         + this.chunkZ
         + ", entityChunkFromDisk="
         + (entityChunk != null && !entityChunk.isTransient())
         + ", lastChunkCompletion={chunk_class="
         + (lastCompletion != null && lastCompletion.chunk() != null ? lastCompletion.chunk().getClass().getName() : "null")
         + ",status="
         + (lastCompletion == null ? "null" : lastCompletion.genStatus())
         + "}, currentGenStatus="
         + this.currentGenStatus
         + ", requestedGenStatus="
         + this.requestedGenStatus
         + ", generationTask="
         + this.generationTask
         + ", generationTaskStatus="
         + this.generationTaskStatus
         + ", priority="
         + this.priority
         + ", priorityLocked="
         + this.priorityLocked
         + ", neighbourRequestedPriority="
         + this.neighbourRequestedPriority
         + ", effective_priority="
         + this.getEffectivePriority(null)
         + ", oldTicketLevel="
         + this.oldTicketLevel
         + ", currentTicketLevel="
         + this.currentTicketLevel
         + ", totalNeighboursUsingThisChunk="
         + this.totalNeighboursUsingThisChunk
         + ", fullNeighbourChunksLoadedBitset="
         + this.fullNeighbourChunksLoadedBitset
         + ", currentChunkStatus="
         + currentFullStatus
         + ", pendingChunkStatus="
         + pendingFullStatus
         + ", is_unload_safe="
         + this.isSafeToUnload()
         + ", killed="
         + this.unloaded
         + "}";
   }

   private static JsonElement serializeStacktraceElement(StackTraceElement element) {
      return element == null ? JsonNull.INSTANCE : new JsonPrimitive(element.toString());
   }

   private static JsonObject serializeCompletable(CallbackCompletable<?> completable) {
      JsonObject ret = new JsonObject();
      if (completable == null) {
         return ret;
      }

      ret.addProperty("valid", Boolean.TRUE);
      boolean isCompleted = completable.isCompleted();
      ret.addProperty("completed", isCompleted);
      if (isCompleted) {
         Throwable throwable = completable.getThrowable();
         if (throwable != null) {
            JsonArray throwableJson = new JsonArray();
            ret.add("throwable", throwableJson);

            for (StackTraceElement element : throwable.getStackTrace()) {
               throwableJson.add(serializeStacktraceElement(element));
            }
         } else {
            Object result = completable.getResult();
            ret.add("result_class", result == null ? JsonNull.INSTANCE : new JsonPrimitive(result.getClass().getName()));
         }
      }

      return ret;
   }

   public JsonObject getDebugJson() {
      JsonObject ret = new JsonObject();
      NewChunkHolder.ChunkCompletion lastCompletion = this.lastChunkCompletion;
      ChunkEntitySlices slices = this.entityChunk;
      PoiChunk poiChunk = this.poiChunk;
      ret.addProperty("chunkX", this.chunkX);
      ret.addProperty("chunkZ", this.chunkZ);
      ret.addProperty("entity_chunk", slices == null ? "null" : "transient=" + slices.isTransient());
      ret.addProperty("poi_chunk", "null=" + (poiChunk == null));
      ret.addProperty("completed_chunk_class", lastCompletion == null ? "null" : lastCompletion.chunk().getClass().getName());
      ret.addProperty("completed_gen_status", lastCompletion == null ? "null" : lastCompletion.genStatus().toString());
      ret.addProperty("priority", Objects.toString(this.priority));
      ret.addProperty("neighbour_requested_priority", Objects.toString(this.neighbourRequestedPriority));
      ret.addProperty("generation_task", Objects.toString(this.generationTask));
      ret.addProperty("is_safe_unload", Objects.toString(this.isSafeToUnload()));
      ret.addProperty("old_ticket_level", this.oldTicketLevel);
      ret.addProperty("current_ticket_level", this.currentTicketLevel);
      ret.addProperty("neighbours_using_chunk", this.totalNeighboursUsingThisChunk);
      JsonObject neighbourWaitState = new JsonObject();
      ret.add("neighbour_state", neighbourWaitState);
      JsonArray blockingGenNeighbours = new JsonArray();
      neighbourWaitState.add("blocking_gen_task", blockingGenNeighbours);

      for (NewChunkHolder blockingGenNeighbour : this.neighboursBlockingGenTask) {
         JsonObject neighbour = new JsonObject();
         blockingGenNeighbours.add(neighbour);
         neighbour.addProperty("chunkX", blockingGenNeighbour.chunkX);
         neighbour.addProperty("chunkZ", blockingGenNeighbour.chunkZ);
      }

      JsonArray neighboursWaitingForUs = new JsonArray();
      neighbourWaitState.add("neighbours_waiting_on_us", neighboursWaitingForUs);

      for (Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry : this.neighboursWaitingForUs.reference2ObjectEntrySet()) {
         NewChunkHolder holder = entry.getKey();
         ChunkStatus status = entry.getValue();
         JsonObject neighbour = new JsonObject();
         neighboursWaitingForUs.add(neighbour);
         neighbour.addProperty("chunkX", holder.chunkX);
         neighbour.addProperty("chunkZ", holder.chunkZ);
         neighbour.addProperty("waiting_for", Objects.toString(status));
      }

      ret.addProperty("pending_chunk_full_status", Objects.toString(this.pendingFullChunkStatus));
      ret.addProperty("current_chunk_full_status", Objects.toString(this.currentFullChunkStatus));
      ret.addProperty("generation_task", Objects.toString(this.generationTask));
      ret.addProperty("requested_generation", Objects.toString(this.requestedGenStatus));
      ret.addProperty("has_entity_load_task", this.entityDataLoadTask != null);
      ret.addProperty("has_poi_load_task", this.poiDataLoadTask != null);
      NewChunkHolder.UnloadTask entityDataUnload = this.entityDataUnload;
      NewChunkHolder.UnloadTask poiDataUnload = this.poiDataUnload;
      NewChunkHolder.UnloadTask chunkDataUnload = this.chunkDataUnload;
      ret.add("entity_unload_completable", serializeCompletable(entityDataUnload == null ? null : entityDataUnload.completable()));
      ret.add("poi_unload_completable", serializeCompletable(poiDataUnload == null ? null : poiDataUnload.completable()));
      ret.add("chunk_unload_completable", serializeCompletable(chunkDataUnload == null ? null : chunkDataUnload.completable()));
      PrioritisedExecutor.PrioritisedTask unloadTask = chunkDataUnload == null ? null : chunkDataUnload.task();
      if (unloadTask == null) {
         ret.addProperty("unload_task_priority", "null");
         ret.addProperty("unload_task_suborder", 0L);
      } else {
         ret.addProperty("unload_task_priority", Objects.toString(unloadTask.getPriority()));
         ret.addProperty("unload_task_suborder", unloadTask.getSubOrder());
      }

      ret.addProperty("killed", this.unloaded);
      return ret;
   }

   public record ChunkCompletion(ChunkAccess chunk, ChunkStatus genStatus) {
   }

   private static final class EntityDataLoadTaskCallback extends NewChunkHolder.GenericDataLoadTaskCallback {
      public EntityDataLoadTaskCallback(Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, NewChunkHolder chunkHolder) {
         super(consumer, chunkHolder);
      }

      @Override
      void internalCancel() {
         super.chunkHolder.entityDataLoadTaskWaiters.remove(this);
         super.chunkHolder.entityDataLoadTask.cancel();
      }
   }

   public abstract static class GenericDataLoadTaskCallback implements Cancellable {
      protected final Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer;
      protected final NewChunkHolder chunkHolder;
      protected boolean completed;
      protected GenericDataLoadTask<?, ?> schedule;
      protected final AtomicBoolean scheduled = new AtomicBoolean();

      public GenericDataLoadTaskCallback(Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, NewChunkHolder chunkHolder) {
         this.consumer = consumer;
         this.chunkHolder = chunkHolder;
      }

      public void schedule() {
         if (this.scheduled.getAndSet(true)) {
            throw new IllegalStateException("Double calling schedule()");
         }

         if (this.schedule != null) {
            this.schedule.scheduleNow();
            this.schedule = null;
         }
      }

      boolean isCompleted() {
         return this.completed;
      }

      private boolean setCompleted() {
         return this.completed ? false : (this.completed = true);
      }

      void markCompleted() {
         if (this.completed) {
            throw new IllegalStateException("May not be completed here");
         }

         this.completed = true;
      }

      void acceptCompleted(GenericDataLoadTask.TaskResult<?, Throwable> result) {
         if (result != null) {
            if (this.completed) {
               this.consumer.accept(result);
            } else {
               throw new IllegalStateException("Cannot be uncompleted at this point");
            }
         } else {
            throw new NullPointerException("Result cannot be null (cancelled)");
         }
      }

      abstract void internalCancel();

      @Override
      public boolean cancel() {
         NewChunkHolder holder = this.chunkHolder;
         ReentrantAreaLock.Node schedulingLock = holder.scheduler.schedulingLockArea.lock(holder.chunkX, holder.chunkZ);

         try {
            if (!this.completed) {
               this.completed = true;
               this.internalCancel();
               return true;
            } else {
               return false;
            }
         } finally {
            holder.scheduler.schedulingLockArea.unlock(schedulingLock);
         }
      }
   }

   private static final class PoiDataLoadTaskCallback extends NewChunkHolder.GenericDataLoadTaskCallback {
      public PoiDataLoadTaskCallback(Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, NewChunkHolder chunkHolder) {
         super(consumer, chunkHolder);
      }

      @Override
      void internalCancel() {
         super.chunkHolder.poiDataLoadTaskWaiters.remove(this);
         super.chunkHolder.poiDataLoadTask.cancel();
      }
   }

   public record SaveStat(boolean savedChunk, boolean savedEntityChunk, boolean savedPoiChunk) {
   }

   record UnloadState(NewChunkHolder holder, ChunkAccess chunk, ChunkEntitySlices entityChunk, PoiChunk poiChunk) {
   }

   public record UnloadTask(CallbackCompletable<CompoundTag> completable, PrioritisedExecutor.PrioritisedTask task, LazyRunnable toRun) {
   }
}
