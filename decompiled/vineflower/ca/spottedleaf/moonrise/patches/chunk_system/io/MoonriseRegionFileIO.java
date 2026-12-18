package ca.spottedleaf.moonrise.patches.chunk_system.io;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.concurrentutil.completable.Completable;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.executor.queue.AreaDependentQueue;
import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import com.universeprojects.config.UniverseConfig;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.invoke.VarHandle;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MoonriseRegionFileIO {
   private static final Logger LOGGER = LoggerFactory.getLogger(MoonriseRegionFileIO.class);
   private static final MoonriseRegionFileIO.RegionFileType[] CACHED_REGIONFILE_TYPES = MoonriseRegionFileIO.RegionFileType.values();

   public static MoonriseRegionFileIO.RegionDataController getControllerFor(ServerLevel world, MoonriseRegionFileIO.RegionFileType type) {
      switch (type) {
         case CHUNK_DATA:
            return world.moonrise$getChunkDataController();
         case POI_DATA:
            return world.moonrise$getPoiChunkDataController();
         case ENTITY_DATA:
            return world.moonrise$getEntityChunkDataController();
         default:
            throw new IllegalStateException("Unknown controller type " + type);
      }
   }

   public static void flushRegionStorages(ServerLevel world) throws IOException {
      for (MoonriseRegionFileIO.RegionFileType type : CACHED_REGIONFILE_TYPES) {
         flushRegionStorages(world, type);
      }
   }

   public static void flushRegionStorages(ServerLevel world, MoonriseRegionFileIO.RegionFileType type) throws IOException {
      getControllerFor(world, type).getCache().flush();
   }

   public static void flush(MinecraftServer server) {
      for (ServerLevel world : server.levelsArray) {
         flush(world);
      }
   }

   public static void flush(ServerLevel world) {
      for (MoonriseRegionFileIO.RegionFileType regionFileType : CACHED_REGIONFILE_TYPES) {
         flush(world, regionFileType);
      }
   }

   public static void flush(ServerLevel world, MoonriseRegionFileIO.RegionFileType type) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);

      for (long failures = 1L; taskController.hasTasks(); failures = ConcurrentUtil.linearLongBackoff(failures, 125000L, 5000000L)) {
         Thread.yield();
      }
   }

   public static void partialFlush(ServerLevel world, int tasksRemaining) {
      long failures = 1L;

      while (true) {
         long totalTasks = 0L;

         for (MoonriseRegionFileIO.RegionFileType regionFileType : CACHED_REGIONFILE_TYPES) {
            totalTasks += getControllerFor(world, regionFileType).getTotalWorkingTasks();
         }

         if (totalTasks <= tasksRemaining) {
            return;
         }

         Thread.yield();
         failures = ConcurrentUtil.linearLongBackoff(failures, 125000L, 5000000L);
      }
   }

   public static Priority getIOBlockingPriorityForCurrentThread() {
      return TickThread.isTickThread() ? Priority.BLOCKING : Priority.HIGHEST;
   }

   public static Priority getPriority(ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
      MoonriseRegionFileIO.ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      return task == null ? Priority.COMPLETING : task.getPriority();
   }

   public static void setPriority(ServerLevel world, int chunkX, int chunkZ, Priority priority) {
      for (MoonriseRegionFileIO.RegionFileType type : CACHED_REGIONFILE_TYPES) {
         setPriority(world, chunkX, chunkZ, type, priority);
      }
   }

   public static void setPriority(ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
      MoonriseRegionFileIO.ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      if (task != null) {
         task.setPriority(priority);
      }
   }

   public static void raisePriority(ServerLevel world, int chunkX, int chunkZ, Priority priority) {
      for (MoonriseRegionFileIO.RegionFileType type : CACHED_REGIONFILE_TYPES) {
         raisePriority(world, chunkX, chunkZ, type, priority);
      }
   }

   public static void raisePriority(ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
      MoonriseRegionFileIO.ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      if (task != null) {
         task.raisePriority(priority);
      }
   }

   public static void lowerPriority(ServerLevel world, int chunkX, int chunkZ, Priority priority) {
      for (MoonriseRegionFileIO.RegionFileType type : CACHED_REGIONFILE_TYPES) {
         lowerPriority(world, chunkX, chunkZ, type, priority);
      }
   }

   public static void lowerPriority(ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
      MoonriseRegionFileIO.ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
      if (task != null) {
         task.lowerPriority(priority);
      }
   }

   public static void scheduleSave(ServerLevel world, int chunkX, int chunkZ, CompoundTag data, MoonriseRegionFileIO.RegionFileType type) {
      scheduleSave(world, chunkX, chunkZ, data, type, Priority.NORMAL);
   }

   public static void scheduleSave(ServerLevel world, int chunkX, int chunkZ, CompoundTag data, MoonriseRegionFileIO.RegionFileType type, Priority priority) {
      scheduleSave(world, chunkX, chunkZ, consumer -> consumer.accept(data, null), null, type, priority);
   }

   public static void scheduleSave(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      CallbackCompletable<CompoundTag> completable,
      PrioritisedExecutor.PrioritisedTask writeTask,
      MoonriseRegionFileIO.RegionFileType type,
      Priority priority
   ) {
      scheduleSave(world, chunkX, chunkZ, completable::addWaiter, writeTask, type, priority);
   }

   public static void scheduleSave(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      Completable<CompoundTag> completable,
      PrioritisedExecutor.PrioritisedTask writeTask,
      MoonriseRegionFileIO.RegionFileType type,
      Priority priority
   ) {
      scheduleSave(world, chunkX, chunkZ, completable::whenComplete, writeTask, type, priority);
   }

   private static void scheduleSave(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      Consumer<BiConsumer<CompoundTag, Throwable>> scheduler,
      PrioritisedExecutor.PrioritisedTask writeTask,
      MoonriseRegionFileIO.RegionFileType type,
      Priority priority
   ) {
      if (!UniverseConfig.disableWorldDataSaving) {
         MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
         boolean[] created = new boolean[1];
         MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write = new MoonriseRegionFileIO.ChunkIOTask.InProgressWrite(writeTask);
         MoonriseRegionFileIO.ChunkIOTask task = taskController.chunkTasks
            .compute(
               CoordinateUtils.getChunkKey(chunkX, chunkZ),
               (keyInMap, taskRunning) -> {
                  if (taskRunning != null && !taskRunning.failedWrite) {
                     taskRunning.pushPendingWrite(write);
                     return (MoonriseRegionFileIO.ChunkIOTask)taskRunning;
                  } else {
                     MoonriseRegionFileIO.ChunkIOTask newTask = new MoonriseRegionFileIO.ChunkIOTask(
                        world, taskController, chunkX, chunkZ, priority, new MoonriseRegionFileIO.ChunkIOTask.InProgressRead()
                     );
                     newTask.pushPendingWrite(write);
                     created[0] = true;
                     return newTask;
                  }
               }
            );
         write.schedule(task, scheduler);
         if (created[0]) {
            taskController.startTask(task);
            task.scheduleWriteCompress();
         } else {
            task.raisePriority(priority);
         }
      }
   }

   public static Cancellable loadAllChunkData(
      ServerLevel world, int chunkX, int chunkZ, Consumer<MoonriseRegionFileIO.RegionFileData> onComplete, boolean intendingToBlock
   ) {
      return loadAllChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, Priority.NORMAL);
   }

   public static Cancellable loadAllChunkData(
      ServerLevel world, int chunkX, int chunkZ, Consumer<MoonriseRegionFileIO.RegionFileData> onComplete, boolean intendingToBlock, Priority priority
   ) {
      return loadChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, priority, CACHED_REGIONFILE_TYPES);
   }

   public static Cancellable loadChunkData(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      Consumer<MoonriseRegionFileIO.RegionFileData> onComplete,
      boolean intendingToBlock,
      MoonriseRegionFileIO.RegionFileType... types
   ) {
      return loadChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, Priority.NORMAL, types);
   }

   public static Cancellable loadChunkData(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      Consumer<MoonriseRegionFileIO.RegionFileData> onComplete,
      boolean intendingToBlock,
      Priority priority,
      MoonriseRegionFileIO.RegionFileType... types
   ) {
      if (types == null) {
         throw new NullPointerException("Types cannot be null");
      }

      if (types.length == 0) {
         throw new IllegalArgumentException("Types cannot be empty");
      }

      MoonriseRegionFileIO.RegionFileData ret = new MoonriseRegionFileIO.RegionFileData();
      Cancellable[] reads = new MoonriseRegionFileIO.CancellableRead[types.length];
      AtomicInteger completions = new AtomicInteger();
      int expectedCompletions = types.length;

      for (int i = 0; i < expectedCompletions; i++) {
         MoonriseRegionFileIO.RegionFileType type = types[i];
         reads[i] = loadDataAsync(world, chunkX, chunkZ, type, (data, throwable) -> {
            if (throwable != null) {
               ret.setThrowable(type, throwable);
            } else {
               ret.setData(type, data);
            }

            if (completions.incrementAndGet() == expectedCompletions) {
               onComplete.accept(ret);
            }
         }, intendingToBlock, priority);
      }

      return new MoonriseRegionFileIO.CancellableReads(reads);
   }

   public static Completable<CompoundTag> loadDataAsync(
      ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, boolean intendingToBlock
   ) {
      return loadDataAsync(world, chunkX, chunkZ, type, intendingToBlock, Priority.NORMAL);
   }

   public static Completable<CompoundTag> loadDataAsync(
      ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, boolean intendingToBlock, Priority priority
   ) {
      Completable<CompoundTag> ret = new Completable<>();
      loadDataAsync(world, chunkX, chunkZ, type, (res, thr) -> {
         if (thr != null) {
            ret.completeExceptionally(thr);
         } else {
            ret.complete(res);
         }
      }, intendingToBlock, priority);
      return ret;
   }

   public static Cancellable loadDataAsync(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      MoonriseRegionFileIO.RegionFileType type,
      BiConsumer<CompoundTag, Throwable> onComplete,
      boolean intendingToBlock
   ) {
      return loadDataAsync(world, chunkX, chunkZ, type, onComplete, intendingToBlock, Priority.NORMAL);
   }

   public static Cancellable loadDataAsync(
      ServerLevel world,
      int chunkX,
      int chunkZ,
      MoonriseRegionFileIO.RegionFileType type,
      BiConsumer<CompoundTag, Throwable> onComplete,
      boolean intendingToBlock,
      Priority priority
   ) {
      MoonriseRegionFileIO.RegionDataController taskController = getControllerFor(world, type);
      MoonriseRegionFileIO.ImmediateCallbackCompletion callbackInfo = new MoonriseRegionFileIO.ImmediateCallbackCompletion();
      long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);
      BiLong1Function<MoonriseRegionFileIO.ChunkIOTask, MoonriseRegionFileIO.ChunkIOTask> compute = (keyInMap, running) -> {
         if (running == null) {
            MoonriseRegionFileIO.ChunkIOTask newTask = new MoonriseRegionFileIO.ChunkIOTask(
               world, taskController, chunkX, chunkZ, priority, new MoonriseRegionFileIO.ChunkIOTask.InProgressRead()
            );
            newTask.inProgressRead.addToAsyncWaiters(onComplete);
            callbackInfo.tasksNeedReadScheduling = true;
            return newTask;
         }

         MoonriseRegionFileIO.ChunkIOTask.InProgressWrite pendingWrite = running.inProgressWrite;
         if (pendingWrite == null) {
            if (!running.inProgressRead.addToAsyncWaiters(onComplete)) {
               callbackInfo.data = running.inProgressRead.value;
               callbackInfo.throwable = running.inProgressRead.throwable;
               callbackInfo.completeNow = true;
               return running;
            } else {
               callbackInfo.read = running.inProgressRead;
               return running;
            }
         } else if (!pendingWrite.addToAsyncWaiters(onComplete)) {
            callbackInfo.data = pendingWrite.value;
            callbackInfo.throwable = pendingWrite.throwable;
            callbackInfo.completeNow = true;
            return running;
         } else {
            callbackInfo.write = pendingWrite;
            return running;
         }
      };
      MoonriseRegionFileIO.ChunkIOTask ret = taskController.chunkTasks.compute(key, compute);
      if (callbackInfo.tasksNeedReadScheduling) {
         taskController.startTask(ret);
         ret.scheduleReadIO();
      } else if (callbackInfo.completeNow) {
         try {
            onComplete.accept(callbackInfo.data == null ? null : callbackInfo.data.copy(), callbackInfo.throwable);
         } catch (Throwable thr) {
            LOGGER.error(
               "Callback " + ConcurrentUtil.genericToString(onComplete) + " synchronously failed to handle chunk data for task " + ret.toString(), thr
            );
         }
      } else {
         ret.raisePriority(priority);
      }

      return new MoonriseRegionFileIO.CancellableRead(onComplete, callbackInfo.read, callbackInfo.write);
   }

   public static CompoundTag loadData(ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority) throws IOException {
      CompletableFuture<CompoundTag> ret = new CompletableFuture<>();
      loadDataAsync(world, chunkX, chunkZ, type, (compound, thr) -> {
         if (thr != null) {
            ret.completeExceptionally(thr);
         } else {
            ret.complete(compound);
         }
      }, true, priority);

      try {
         return ret.join();
      } catch (CompletionException ex) {
         throw new IOException(ex);
      }
   }

   private static final class CancellableRead implements Cancellable {
      private BiConsumer<CompoundTag, Throwable> callback;
      private MoonriseRegionFileIO.ChunkIOTask.InProgressRead read;
      private MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write;

      private CancellableRead(
         BiConsumer<CompoundTag, Throwable> callback,
         MoonriseRegionFileIO.ChunkIOTask.InProgressRead read,
         MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write
      ) {
         this.callback = callback;
         this.read = read;
         this.write = write;
      }

      @Override
      public boolean cancel() {
         BiConsumer<CompoundTag, Throwable> callback = this.callback;
         MoonriseRegionFileIO.ChunkIOTask.InProgressRead read = this.read;
         MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write = this.write;
         if (callback != null && (read != null || write != null)) {
            this.callback = null;
            this.read = null;
            this.write = null;
            if (read != null) {
               return read.cancel(callback);
            } else if (write != null) {
               return write.cancel(callback);
            } else {
               throw new InternalError();
            }
         } else {
            return false;
         }
      }
   }

   private static final class CancellableReads implements Cancellable {
      private Cancellable[] reads;
      private static final VarHandle READS_HANDLE = ConcurrentUtil.getVarHandle(MoonriseRegionFileIO.CancellableReads.class, "reads", Cancellable[].class);

      private CancellableReads(Cancellable[] reads) {
         this.reads = reads;
      }

      @Override
      public boolean cancel() {
         Cancellable[] reads = (Cancellable[])READS_HANDLE.getAndSet((MoonriseRegionFileIO.CancellableReads)this, (Cancellable[])((Cancellable[])null));
         if (reads == null) {
            return false;
         }

         boolean ret = false;

         for (Cancellable read : reads) {
            ret |= read.cancel();
         }

         return ret;
      }
   }

   private static final class ChunkIOTask {
      private final ServerLevel world;
      private final MoonriseRegionFileIO.RegionDataController regionDataController;
      private final int chunkX;
      private final int chunkZ;
      private Priority priority;
      private PrioritisedExecutor.PrioritisedTask currentTask;
      private final MoonriseRegionFileIO.ChunkIOTask.InProgressRead inProgressRead;
      private volatile MoonriseRegionFileIO.ChunkIOTask.InProgressWrite inProgressWrite;
      private final ReferenceOpenHashSet<MoonriseRegionFileIO.ChunkIOTask.InProgressWrite> allPendingWrites = new ReferenceOpenHashSet<>();
      private MoonriseRegionFileIO.RegionDataController.ReadData readData;
      private MoonriseRegionFileIO.RegionDataController.WriteData writeData;
      private boolean failedWrite;

      public ChunkIOTask(
         ServerLevel world,
         MoonriseRegionFileIO.RegionDataController regionDataController,
         int chunkX,
         int chunkZ,
         Priority priority,
         MoonriseRegionFileIO.ChunkIOTask.InProgressRead inProgressRead
      ) {
         this.world = world;
         this.regionDataController = regionDataController;
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
         this.priority = priority;
         this.inProgressRead = inProgressRead;
      }

      public Priority getPriority() {
         synchronized (this) {
            return this.priority;
         }
      }

      private void updatePriority(Priority priority) {
         this.priority = priority;
         if (this.currentTask != null) {
            this.currentTask.setPriority(priority);
         }

         for (MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write : this.allPendingWrites) {
            if (write.writeTask != null) {
               write.writeTask.setPriority(priority);
            }
         }
      }

      public boolean setPriority(Priority priority) {
         synchronized (this) {
            if (this.priority == priority) {
               return false;
            }

            this.updatePriority(priority);
            return true;
         }
      }

      public boolean raisePriority(Priority priority) {
         synchronized (this) {
            if (this.priority.isHigherOrEqualPriority(priority)) {
               return false;
            }

            this.updatePriority(priority);
            return true;
         }
      }

      public boolean lowerPriority(Priority priority) {
         synchronized (this) {
            if (this.priority.isLowerOrEqualPriority(priority)) {
               return false;
            }

            this.updatePriority(priority);
            return true;
         }
      }

      private void pushPendingWrite(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write) {
         this.inProgressWrite = write;
         synchronized (this) {
            this.allPendingWrites.add(write);
            if (write.writeTask != null) {
               write.writeTask.setPriority(this.priority);
            }
         }
      }

      private void pendingWriteComplete(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write) {
         synchronized (this) {
            this.allPendingWrites.remove(write);
         }
      }

      public void scheduleReadIO() {
         PrioritisedExecutor.PrioritisedTask task;
         synchronized (this) {
            task = this.regionDataController.createRegionIoTask(this.chunkX, this.chunkZ, this::performReadIO, this.priority);
            this.currentTask = task;
         }

         task.queue();
      }

      private void performReadIO() {
         MoonriseRegionFileIO.ChunkIOTask.InProgressRead read = this.inProgressRead;
         long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
         boolean[] canRead = new boolean[]{true};
         if (read.hasNoWaiters()) {
            MoonriseRegionFileIO.ChunkIOTask inMap = this.regionDataController
               .chunkTasks
               .compute(
                  chunkKey,
                  (keyInMap, valueInMap) -> {
                     if (valueInMap == null) {
                        throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                     }

                     if (valueInMap != this) {
                        throw new IllegalStateException(
                           "Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!"
                        );
                     }

                     if (!read.hasNoWaiters()) {
                        return (MoonriseRegionFileIO.ChunkIOTask)valueInMap;
                     }

                     canRead[0] = false;
                     return (MoonriseRegionFileIO.ChunkIOTask)(valueInMap.inProgressWrite != null ? valueInMap : null);
                  }
               );
            if (inMap == null) {
               this.regionDataController.endTask(this);
               return;
            }
         }

         if (canRead[0]) {
            MoonriseRegionFileIO.RegionDataController.ReadData readData = null;
            Throwable throwable = null;

            try {
               readData = this.regionDataController.readData(this.chunkX, this.chunkZ);
            } catch (Throwable thr) {
               throwable = thr;
               MoonriseRegionFileIO.LOGGER.error("Failed to read chunk data for task: " + this.toString(), thr);
            }

            if (throwable != null) {
               this.finishRead(null, throwable);
            } else {
               switch (readData.result()) {
                  case NO_DATA:
                  case SYNC_READ:
                     this.finishRead(readData.syncRead(), null);
                     break;
                  case HAS_DATA:
                     this.readData = readData;
                     this.scheduleReadDecompress();
                     return;
                  default:
                     throw new IllegalStateException("Unknown state: " + readData.result());
               }
            }
         }

         if (!this.tryAbortWrite()) {
            this.scheduleWriteCompress();
         }
      }

      private void scheduleReadDecompress() {
         PrioritisedExecutor.PrioritisedTask task;
         synchronized (this) {
            task = this.regionDataController.compressionExecutor.createTask(this::performReadDecompress, this.priority);
            this.currentTask = task;
         }

         task.queue();
      }

      private void performReadDecompress() {
         MoonriseRegionFileIO.RegionDataController.ReadData readData = this.readData;
         this.readData = null;
         CompoundTag compoundTag = null;
         Throwable throwable = null;

         try {
            compoundTag = this.regionDataController.finishRead(this.chunkX, this.chunkZ, readData);
         } catch (Throwable thr) {
            throwable = thr;
            MoonriseRegionFileIO.LOGGER.error("Failed to decompress chunk data for task: " + this.toString(), thr);
         }

         if (throwable == null && compoundTag == null) {
            this.scheduleReadIO();
         } else {
            this.finishRead(compoundTag, throwable);
            if (!this.tryAbortWrite()) {
               this.scheduleWriteCompress();
            }
         }
      }

      private void finishRead(CompoundTag compoundTag, Throwable throwable) {
         this.inProgressRead.complete(this, compoundTag, throwable);
      }

      public void scheduleWriteCompress() {
         MoonriseRegionFileIO.ChunkIOTask.InProgressWrite inProgressWrite = this.inProgressWrite;
         PrioritisedExecutor.PrioritisedTask task;
         synchronized (this) {
            task = this.regionDataController.compressionExecutor.createTask(() -> this.performWriteCompress(inProgressWrite), this.priority);
            this.currentTask = task;
         }

         inProgressWrite.addToWaiters(this, (data, throwable) -> task.queue());
      }

      private boolean tryAbortWrite() {
         long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
         if (this.inProgressWrite == null) {
            MoonriseRegionFileIO.ChunkIOTask inMap = this.regionDataController
               .chunkTasks
               .compute(
                  chunkKey,
                  (keyInMap, valueInMap) -> {
                     if (valueInMap == null) {
                        throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                     } else if (valueInMap != this) {
                        throw new IllegalStateException(
                           "Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!"
                        );
                     } else {
                        return (MoonriseRegionFileIO.ChunkIOTask)(valueInMap.inProgressWrite != null ? valueInMap : null);
                     }
                  }
               );
            if (inMap == null) {
               this.regionDataController.endTask(this);
               return true;
            }
         }

         return false;
      }

      private void performWriteCompress(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite inProgressWrite) {
         if (!inProgressWrite.isComplete()) {
            throw new IllegalStateException("Should be writable");
         }

         MoonriseRegionFileIO.RegionDataController.WriteData writeData = null;
         boolean failedWrite = false;
         if (inProgressWrite.throwable != null) {
            MoonriseRegionFileIO.LOGGER.error("Serialization task for chunk data failed: " + this.toString(), inProgressWrite.throwable);
         } else {
            try {
               writeData = this.regionDataController.startWrite(this.chunkX, this.chunkZ, inProgressWrite.value);
            } catch (Throwable thr) {
               failedWrite = thr instanceof IOException;
               MoonriseRegionFileIO.LOGGER.error("Failed to write chunk data for task: " + this.toString(), thr);
            }
         }

         if (writeData == null) {
            if (!this.tryCompleteWrite(inProgressWrite, failedWrite)) {
               this.scheduleWriteCompress();
            }
         } else {
            this.writeData = writeData;
            this.scheduleWriteIO(inProgressWrite);
         }
      }

      private void scheduleWriteIO(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite inProgressWrite) {
         PrioritisedExecutor.PrioritisedTask task;
         synchronized (this) {
            task = this.regionDataController.createRegionIoTask(this.chunkX, this.chunkZ, () -> this.runWriteIO(inProgressWrite), this.priority);
            this.currentTask = task;
         }

         task.queue();
      }

      private void runWriteIO(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite inProgressWrite) {
         MoonriseRegionFileIO.RegionDataController.WriteData writeData = this.writeData;
         this.writeData = null;
         boolean failedWrite = false;

         try {
            this.regionDataController.finishWrite(this.chunkX, this.chunkZ, writeData);
            if (this.world.paperConfig().chunks.flushRegionsOnSave) {
               RegionFile regionFile = this.regionDataController.getCache().moonrise$getRegionFileIfLoaded(this.chunkX, this.chunkZ);
               if (regionFile != null) {
                  regionFile.flush();
               }
            }
         } catch (Throwable thr) {
            failedWrite = thr instanceof IOException;
            MoonriseRegionFileIO.LOGGER.error("Failed to write chunk data for task: " + this.toString(), thr);
         }

         if (!this.tryCompleteWrite(inProgressWrite, failedWrite)) {
            this.scheduleWriteCompress();
         }
      }

      private boolean tryCompleteWrite(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite written, boolean failedWrite) {
         long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
         boolean[] done = new boolean[]{false};
         this.regionDataController
            .chunkTasks
            .compute(
               chunkKey,
               (keyInMap, valueInMap) -> {
                  if (valueInMap == null) {
                     throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                  } else if (valueInMap != this) {
                     throw new IllegalStateException(
                        "Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!"
                     );
                  } else if (valueInMap.inProgressWrite == written) {
                     valueInMap.failedWrite = failedWrite;
                     done[0] = true;
                     return (MoonriseRegionFileIO.ChunkIOTask)(failedWrite ? valueInMap : null);
                  } else {
                     return (MoonriseRegionFileIO.ChunkIOTask)valueInMap;
                  }
               }
            );
         if (done[0]) {
            this.regionDataController.endTask(this);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public String toString() {
         return "Task for world: '"
            + WorldUtil.getWorldName(this.world)
            + "' at ("
            + this.chunkX
            + ","
            + this.chunkZ
            + ") type: "
            + this.regionDataController.type.name()
            + ", hash: "
            + this.hashCode();
      }

      private static final class InProgressRead {
         private static final Logger LOGGER = LoggerFactory.getLogger(MoonriseRegionFileIO.ChunkIOTask.InProgressRead.class);
         private CompoundTag value;
         private Throwable throwable;
         private final MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>> callbacks = new MultiThreadedQueue<>();

         public boolean hasNoWaiters() {
            return this.callbacks.isEmpty();
         }

         public boolean addToAsyncWaiters(BiConsumer<CompoundTag, Throwable> callback) {
            return this.callbacks.add(callback);
         }

         public boolean cancel(BiConsumer<CompoundTag, Throwable> callback) {
            return this.callbacks.remove(callback);
         }

         public void complete(MoonriseRegionFileIO.ChunkIOTask task, CompoundTag value, Throwable throwable) {
            this.value = value;
            this.throwable = throwable;

            BiConsumer<CompoundTag, Throwable> consumer;
            while ((consumer = this.callbacks.pollOrBlockAdds()) != null) {
               try {
                  consumer.accept(value == null ? null : value.copy(), throwable);
               } catch (Throwable thr) {
                  LOGGER.error("Callback " + ConcurrentUtil.genericToString(consumer) + " failed to handle chunk data (read) for task " + task.toString(), thr);
               }
            }
         }
      }

      private static final class InProgressWrite {
         private static final Logger LOGGER = LoggerFactory.getLogger(MoonriseRegionFileIO.ChunkIOTask.InProgressWrite.class);
         private CompoundTag value;
         private Throwable throwable;
         private volatile boolean complete;
         private final MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>> callbacks = new MultiThreadedQueue<>();
         private final PrioritisedExecutor.PrioritisedTask writeTask;

         public InProgressWrite(PrioritisedExecutor.PrioritisedTask writeTask) {
            this.writeTask = writeTask;
         }

         public boolean isComplete() {
            return this.complete;
         }

         public void schedule(MoonriseRegionFileIO.ChunkIOTask task, Consumer<BiConsumer<CompoundTag, Throwable>> scheduler) {
            scheduler.accept((data, throwable) -> this.complete(task, data, throwable));
         }

         public boolean addToAsyncWaiters(BiConsumer<CompoundTag, Throwable> callback) {
            return this.callbacks.add(callback);
         }

         public void addToWaiters(MoonriseRegionFileIO.ChunkIOTask task, BiConsumer<CompoundTag, Throwable> consumer) {
            if (!this.callbacks.add(consumer)) {
               this.syncAccept(task, consumer, this.value, this.throwable);
            }
         }

         private void syncAccept(MoonriseRegionFileIO.ChunkIOTask task, BiConsumer<CompoundTag, Throwable> consumer, CompoundTag value, Throwable throwable) {
            try {
               consumer.accept(value == null ? null : value.copy(), throwable);
            } catch (Throwable thr) {
               LOGGER.error("Callback " + ConcurrentUtil.genericToString(consumer) + " failed to handle chunk data (write) for task " + task.toString(), thr);
            }
         }

         public void complete(MoonriseRegionFileIO.ChunkIOTask task, CompoundTag value, Throwable throwable) {
            this.value = value;
            this.throwable = throwable;
            this.complete = true;
            task.pendingWriteComplete(this);

            BiConsumer<CompoundTag, Throwable> consumer;
            while ((consumer = this.callbacks.pollOrBlockAdds()) != null) {
               this.syncAccept(task, consumer, value, throwable);
            }
         }

         public boolean cancel(BiConsumer<CompoundTag, Throwable> callback) {
            return this.callbacks.remove(callback);
         }
      }
   }

   private static final class ImmediateCallbackCompletion {
      private CompoundTag data;
      private Throwable throwable;
      private boolean completeNow;
      private boolean tasksNeedReadScheduling;
      private MoonriseRegionFileIO.ChunkIOTask.InProgressRead read;
      private MoonriseRegionFileIO.ChunkIOTask.InProgressWrite write;
   }

   public abstract static class RegionDataController {
      public final MoonriseRegionFileIO.RegionFileType type;
      private final PrioritisedExecutor compressionExecutor;
      private final ConcurrentLong2ReferenceChainedHashTable<MoonriseRegionFileIO.ChunkIOTask> chunkTasks = new ConcurrentLong2ReferenceChainedHashTable<>();
      private final AreaDependentQueue regionIoQueue;
      private final AtomicLong inProgressTasks = new AtomicLong();

      public RegionDataController(MoonriseRegionFileIO.RegionFileType type, PrioritisedExecutor ioExecutor, PrioritisedExecutor compressionExecutor) {
         this.type = type;
         this.compressionExecutor = compressionExecutor;
         this.regionIoQueue = new AreaDependentQueue(ioExecutor, 5);
      }

      public PrioritisedExecutor.PrioritisedTask createRegionIoTask(int chunkX, int chunkZ, Runnable run, Priority priority) {
         return this.regionIoQueue.createTask(chunkX >> 5, chunkZ >> 5, 0, run, priority);
      }

      final void startTask(MoonriseRegionFileIO.ChunkIOTask task) {
         this.inProgressTasks.getAndIncrement();
      }

      final void endTask(MoonriseRegionFileIO.ChunkIOTask task) {
         this.inProgressTasks.getAndDecrement();
      }

      public boolean hasTasks() {
         return this.inProgressTasks.get() != 0L;
      }

      public long getTotalWorkingTasks() {
         return this.inProgressTasks.get();
      }

      public abstract RegionFileStorage getCache();

      public abstract MoonriseRegionFileIO.RegionDataController.WriteData startWrite(int var1, int var2, CompoundTag var3) throws IOException;

      public abstract void finishWrite(int var1, int var2, MoonriseRegionFileIO.RegionDataController.WriteData var3) throws IOException;

      public abstract MoonriseRegionFileIO.RegionDataController.ReadData readData(int var1, int var2) throws IOException;

      public abstract CompoundTag finishRead(int var1, int var2, MoonriseRegionFileIO.RegionDataController.ReadData var3) throws IOException;

      public interface IORunnable {
         void run(RegionFile var1) throws IOException;
      }

      public record ReadData(
         MoonriseRegionFileIO.RegionDataController.ReadData.ReadResult result, DataInputStream input, CompoundTag syncRead, int recalculateCount
      ) {
         public enum ReadResult {
            NO_DATA,
            HAS_DATA,
            SYNC_READ;
         }
      }

      public record WriteData(
         CompoundTag input,
         MoonriseRegionFileIO.RegionDataController.WriteData.WriteResult result,
         DataOutputStream output,
         MoonriseRegionFileIO.RegionDataController.IORunnable write
      ) {
         public enum WriteResult {
            WRITE,
            DELETE;
         }
      }
   }

   public static final class RegionFileData {
      private final boolean[] hasResult = new boolean[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];
      private final CompoundTag[] data = new CompoundTag[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];
      private final Throwable[] throwables = new Throwable[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];

      public void setData(MoonriseRegionFileIO.RegionFileType type, CompoundTag data) {
         int index = type.ordinal();
         if (this.hasResult[index]) {
            throw new IllegalArgumentException("Result already exists for type " + type);
         }

         this.hasResult[index] = true;
         this.data[index] = data;
      }

      public void setThrowable(MoonriseRegionFileIO.RegionFileType type, Throwable throwable) {
         int index = type.ordinal();
         if (this.hasResult[index]) {
            throw new IllegalArgumentException("Result already exists for type " + type);
         }

         this.hasResult[index] = true;
         this.throwables[index] = throwable;
      }

      public boolean hasResult(MoonriseRegionFileIO.RegionFileType type) {
         return this.hasResult[type.ordinal()];
      }

      public CompoundTag getData(MoonriseRegionFileIO.RegionFileType type) {
         int index = type.ordinal();
         if (!this.hasResult[index]) {
            throw new IllegalArgumentException("Result does not exist for type " + type);
         } else {
            return this.data[index];
         }
      }

      public Throwable getThrowable(MoonriseRegionFileIO.RegionFileType type) {
         int index = type.ordinal();
         if (!this.hasResult[index]) {
            throw new IllegalArgumentException("Result does not exist for type " + type);
         } else {
            return this.throwables[index];
         }
      }
   }

   public enum RegionFileType {
      CHUNK_DATA,
      POI_DATA,
      ENTITY_DATA;
   }
}
