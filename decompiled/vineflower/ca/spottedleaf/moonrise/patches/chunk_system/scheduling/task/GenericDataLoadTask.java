package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class GenericDataLoadTask<OnMain, FinalCompletion> {
   private static final Logger LOGGER = LoggerFactory.getLogger(GenericDataLoadTask.class);
   protected static final CompoundTag CANCELLED_DATA = new CompoundTag();
   protected final AtomicLong stageAndReferenceCount = new AtomicLong(0L);
   protected static final long STAGE_MASK = 4294967295L;
   protected static final long STAGE_CANCELLED = 4294967295L;
   protected static final long STAGE_NOT_STARTED = 0L;
   protected static final long STAGE_LOADING = 1L;
   protected static final long STAGE_PROCESSING = 2L;
   protected static final long STAGE_COMPLETED = 3L;
   protected final GenericDataLoadTask.LoadDataFromDiskTask loadDataFromDiskTask;
   protected final PrioritisedExecutor.PrioritisedTask processOffMain;
   protected final PrioritisedExecutor.PrioritisedTask processOnMain;
   protected final ChunkTaskScheduler scheduler;
   protected final ServerLevel world;
   protected final int chunkX;
   protected final int chunkZ;
   protected final MoonriseRegionFileIO.RegionFileType type;

   public GenericDataLoadTask(
      ChunkTaskScheduler scheduler, ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, Priority priority
   ) {
      this.scheduler = scheduler;
      this.world = world;
      this.chunkX = chunkX;
      this.chunkZ = chunkZ;
      this.type = type;
      GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOnMainTask mainTask;
      if (this.hasOnMain()) {
         mainTask = new GenericDataLoadTask.ProcessOnMainTask();
         this.processOnMain = this.createOnMain(mainTask, priority);
      } else {
         mainTask = null;
         this.processOnMain = null;
      }

      GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOffMainTask offMainTask;
      if (this.hasOffMain()) {
         offMainTask = new GenericDataLoadTask.ProcessOffMainTask(mainTask);
         this.processOffMain = this.createOffMain(offMainTask, priority);
      } else {
         offMainTask = null;
         this.processOffMain = null;
      }

      if (this.processOffMain == null && this.processOnMain == null) {
         throw new IllegalStateException("Illegal class implementation: " + this.getClass().getName() + ", should be able to schedule at least one task!");
      }

      this.loadDataFromDiskTask = new GenericDataLoadTask.LoadDataFromDiskTask(
         world, chunkX, chunkZ, type, new GenericDataLoadTask.DataLoadCallback(offMainTask, mainTask), priority
      );
   }

   protected abstract boolean hasOffMain();

   protected abstract boolean hasOnMain();

   protected abstract PrioritisedExecutor.PrioritisedTask createOffMain(Runnable var1, Priority var2);

   protected abstract PrioritisedExecutor.PrioritisedTask createOnMain(Runnable var1, Priority var2);

   protected abstract GenericDataLoadTask.TaskResult<OnMain, Throwable> runOffMain(CompoundTag var1, Throwable var2);

   protected abstract GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> runOnMain(OnMain var1, Throwable var2);

   protected abstract void onComplete(GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> var1);

   protected abstract GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> completeOnMainOffMain(OnMain var1, Throwable var2);

   @Override
   public String toString() {
      return "GenericDataLoadTask{class: "
         + this.getClass().getName()
         + ", world: "
         + WorldUtil.getWorldName(this.world)
         + ", chunk: ("
         + this.chunkX
         + ","
         + this.chunkZ
         + "), hashcode: "
         + System.identityHashCode(this)
         + ", priority: "
         + this.getPriority()
         + ", type: "
         + this.type.toString()
         + "}";
   }

   public Priority getPriority() {
      return this.processOnMain != null ? this.processOnMain.getPriority() : this.processOffMain.getPriority();
   }

   public void lowerPriority(Priority priority) {
      if (this.processOffMain != null) {
         this.processOffMain.lowerPriority(priority);
      }

      if (this.processOnMain != null) {
         this.processOnMain.lowerPriority(priority);
      }
   }

   public void setPriority(Priority priority) {
      this.loadDataFromDiskTask.raisePriority(priority);
      if (this.processOffMain != null) {
         this.processOffMain.setPriority(priority);
      }

      if (this.processOnMain != null) {
         this.processOnMain.setPriority(priority);
      }
   }

   public void raisePriority(Priority priority) {
      this.loadDataFromDiskTask.raisePriority(priority);
      if (this.processOffMain != null) {
         this.processOffMain.raisePriority(priority);
      }

      if (this.processOnMain != null) {
         this.processOnMain.raisePriority(priority);
      }
   }

   public boolean schedule(boolean delay) {
      if (this.stageAndReferenceCount.get() != 0L || !this.stageAndReferenceCount.compareAndSet(0L, 4294967297L)) {
         int failures = 0;
         long curr = this.stageAndReferenceCount.get();

         while ((curr & 4294967295L) != 4294967295L && (curr & 4294967295L) != 3L) {
            if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, curr + 4294967296L))) {
               return false;
            }

            failures++;

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }
         }

         return false;
      } else if (!delay) {
         this.scheduleNow();
         return false;
      } else {
         return true;
      }
   }

   public void scheduleNow() {
      this.loadDataFromDiskTask.schedule();
   }

   private boolean advanceStage(long expect, long to) {
      int failures = 0;
      long curr = this.stageAndReferenceCount.get();

      while ((curr & 4294967295L) == expect) {
         long newVal = curr & -4294967296L | to;
         if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, newVal))) {
            return true;
         }

         failures++;

         for (int i = 0; i < failures; i++) {
            ConcurrentUtil.backoff();
         }
      }

      return false;
   }

   public boolean cancel() {
      int failures = 0;
      long curr = this.stageAndReferenceCount.get();

      while ((curr & 4294967295L) != 3L && (curr & 4294967295L) != 4294967295L) {
         if ((curr & 4294967295L) != 0L && (curr & -4294967296L) != 4294967296L) {
            if ((curr & -4294967296L) == 0L) {
               throw new IllegalStateException("Reference count cannot be zero here");
            }

            long newVal = curr - 4294967296L;
            if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, newVal))) {
               return false;
            }
         } else {
            long newVal = 4294967295L;
            if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, 4294967295L))) {
               this.loadDataFromDiskTask.cancel();
               if (this.processOffMain != null) {
                  this.processOffMain.cancel();
               }

               if (this.processOnMain != null) {
                  this.processOnMain.cancel();
               }

               this.onComplete(null);
               return true;
            }
         }

         failures++;

         for (int i = 0; i < failures; i++) {
            ConcurrentUtil.backoff();
         }
      }

      return false;
   }

   private final class DataLoadCallback implements BiConsumer<CompoundTag, Throwable> {
      private final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOffMainTask offMainTask;
      private final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOnMainTask onMainTask;

      public DataLoadCallback(
         final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOffMainTask offMainTask,
         final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOnMainTask onMainTask
      ) {
         this.offMainTask = offMainTask;
         this.onMainTask = onMainTask;
      }

      public void accept(CompoundTag compoundTag, Throwable throwable) {
         if (GenericDataLoadTask.this.stageAndReferenceCount.get() != 4294967295L) {
            try {
               if (compoundTag == GenericDataLoadTask.CANCELLED_DATA) {
                  GenericDataLoadTask.LOGGER.error("Data callback says cancelled, but stage does not?");
                  return;
               }

               if (GenericDataLoadTask.this.processOffMain != null) {
                  this.offMainTask.data = compoundTag;
                  this.offMainTask.throwable = throwable;
                  GenericDataLoadTask.this.processOffMain.queue();
                  return;
               }

               this.onMainTask.data = (OnMain)compoundTag;
               this.onMainTask.throwable = throwable;
               GenericDataLoadTask.this.processOnMain.queue();
            } catch (Throwable thr2) {
               GenericDataLoadTask.LOGGER.error("Failed I/O callback for task: " + GenericDataLoadTask.this.toString(), thr2);
               GenericDataLoadTask.this.scheduler
                  .unrecoverableChunkSystemFailure(
                     GenericDataLoadTask.this.chunkX,
                     GenericDataLoadTask.this.chunkZ,
                     Map.of("Callback throwable", ChunkTaskScheduler.stringIfNull(throwable)),
                     thr2
                  );
            }
         }
      }
   }

   protected static final class LoadDataFromDiskTask {
      private volatile int priority;
      private static final VarHandle PRIORITY_HANDLE = ConcurrentUtil.getVarHandle(GenericDataLoadTask.LoadDataFromDiskTask.class, "priority", int.class);
      private static final int PRIORITY_EXECUTED = Integer.MIN_VALUE;
      private static final int PRIORITY_LOAD_SCHEDULED = 1073741824;
      private static final int PRIORITY_UNLOAD_SCHEDULED = 536870912;
      private static final int PRIORITY_FLAGS = -65536;
      private final ServerLevel world;
      private final int chunkX;
      private final int chunkZ;
      private final MoonriseRegionFileIO.RegionFileType type;
      private Cancellable dataLoadTask;
      private Cancellable dataUnloadCancellable;
      private PrioritisedExecutor.PrioritisedTask dataUnloadTask;
      private final BiConsumer<CompoundTag, Throwable> onComplete;
      private final AtomicBoolean scheduled = new AtomicBoolean();

      private final int getPriorityVolatile() {
         return (int)PRIORITY_HANDLE.getVolatile((GenericDataLoadTask.LoadDataFromDiskTask)this);
      }

      private final int compareAndExchangePriorityVolatile(int expect, int update) {
         return (int)PRIORITY_HANDLE.compareAndExchange((GenericDataLoadTask.LoadDataFromDiskTask)this, (int)expect, (int)update);
      }

      private final int getAndOrPriorityVolatile(int val) {
         return (int)PRIORITY_HANDLE.getAndBitwiseOr((GenericDataLoadTask.LoadDataFromDiskTask)this, (int)val);
      }

      private final void setPriorityPlain(int val) {
         PRIORITY_HANDLE.set((GenericDataLoadTask.LoadDataFromDiskTask)this, (int)val);
      }

      public LoadDataFromDiskTask(
         ServerLevel world, int chunkX, int chunkZ, MoonriseRegionFileIO.RegionFileType type, BiConsumer<CompoundTag, Throwable> onComplete, Priority priority
      ) {
         if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + priority);
         }

         this.world = world;
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
         this.type = type;
         this.onComplete = onComplete;
         this.setPriorityPlain(priority.priority);
      }

      private void complete(CompoundTag data, Throwable throwable) {
         try {
            this.onComplete.accept(data, throwable);
         } catch (Throwable thr2) {
            this.world
               .moonrise$getChunkTaskScheduler()
               .unrecoverableChunkSystemFailure(
                  this.chunkX,
                  this.chunkZ,
                  Map.of("Completed throwable", ChunkTaskScheduler.stringIfNull(throwable), "Regionfile type", ChunkTaskScheduler.stringIfNull(this.type)),
                  thr2
               );
         }
      }

      private boolean markExecuting() {
         return (this.getAndOrPriorityVolatile(Integer.MIN_VALUE) & -2147483648) == 0;
      }

      private boolean isMarkedExecuted() {
         return (this.getPriorityVolatile() & -2147483648) != 0;
      }

      public void lowerPriority(Priority priority) {
         if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + priority);
         }

         int failures = 0;
         int curr = this.getPriorityVolatile();

         while ((curr & -2147483648) == 0) {
            if ((curr & 1073741824) != 0) {
               MoonriseRegionFileIO.lowerPriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
               return;
            }

            if ((curr & 536870912) != 0 && this.dataUnloadTask != null) {
               this.dataUnloadTask.lowerPriority(priority);
            }

            if (!priority.isHigherPriority(curr & 65535)) {
               return;
            }

            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | curr & -65536))) {
               return;
            }

            failures++;

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }
         }
      }

      public void setPriority(Priority priority) {
         if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + priority);
         }

         int failures = 0;
         int curr = this.getPriorityVolatile();

         while ((curr & -2147483648) == 0) {
            if ((curr & 1073741824) != 0) {
               MoonriseRegionFileIO.setPriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
               return;
            }

            if ((curr & 536870912) != 0 && this.dataUnloadTask != null) {
               this.dataUnloadTask.setPriority(priority);
            }

            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | curr & -65536))) {
               return;
            }

            failures++;

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }
         }
      }

      public void raisePriority(Priority priority) {
         if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + priority);
         }

         int failures = 0;
         int curr = this.getPriorityVolatile();

         while ((curr & -2147483648) == 0) {
            if ((curr & 1073741824) != 0) {
               MoonriseRegionFileIO.raisePriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
               return;
            }

            if ((curr & 536870912) != 0 && this.dataUnloadTask != null) {
               this.dataUnloadTask.raisePriority(priority);
            }

            if (!priority.isLowerPriority(curr & 65535)) {
               return;
            }

            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | curr & -65536))) {
               return;
            }

            failures++;

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }
         }
      }

      public void cancel() {
         if ((this.getAndOrPriorityVolatile(Integer.MIN_VALUE) & -2147483648) == 0) {
            if (this.dataUnloadCancellable != null) {
               this.dataUnloadCancellable.cancel();
            }

            if (this.dataLoadTask != null) {
               this.dataLoadTask.cancel();
            }

            this.complete(GenericDataLoadTask.CANCELLED_DATA, null);
         }
      }

      public void schedule() {
         if (this.scheduled.getAndSet(true)) {
            throw new IllegalStateException("schedule() called twice");
         }

         int priority = this.getPriorityVolatile();
         if ((priority & -2147483648) == 0) {
            BiConsumer<CompoundTag, Throwable> consumer = (data, thr) -> {
               if (this.markExecuting()) {
                  this.complete(data, thr);
               }
            };
            Priority initialPriority = Priority.getPriority(priority);
            boolean scheduledUnload = false;
            NewChunkHolder holder = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.chunkX, this.chunkZ);
            if (holder != null) {
               BiConsumer<CompoundTag, Throwable> unloadConsumer = (data, thr) -> {
                  if (data != null) {
                     consumer.accept(data, null);
                  } else {
                     this.schedule(false, consumer, Priority.getPriority(this.getPriorityVolatile() & 65535));
                  }
               };
               Cancellable unloadCancellable = null;
               CompoundTag syncComplete = null;
               NewChunkHolder.UnloadTask unloadTask = holder.getUnloadTask(this.type);
               CallbackCompletable<CompoundTag> unloadCompletable = unloadTask == null ? null : unloadTask.completable();
               if (unloadCompletable != null) {
                  unloadCancellable = unloadCompletable.addAsynchronousWaiter(unloadConsumer);
                  if (unloadCancellable == null) {
                     syncComplete = unloadCompletable.getResult();
                  }
               }

               if (syncComplete != null) {
                  consumer.accept(syncComplete, null);
                  return;
               }

               if (unloadCancellable != null) {
                  scheduledUnload = true;
                  this.dataUnloadCancellable = unloadCancellable;
                  this.dataUnloadTask = unloadTask.task();
               }
            }

            this.schedule(scheduledUnload, consumer, initialPriority);
         }
      }

      private void schedule(boolean scheduledUnload, BiConsumer<CompoundTag, Throwable> consumer, Priority initialPriority) {
         int priority = this.getPriorityVolatile();
         if ((priority & -2147483648) == 0) {
            if (!scheduledUnload) {
               this.dataLoadTask = MoonriseRegionFileIO.loadDataAsync(
                  this.world, this.chunkX, this.chunkZ, this.type, consumer, initialPriority.isHigherPriority(Priority.NORMAL), initialPriority
               );
            }

            int failures = 0;

            while (priority != (priority = this.compareAndExchangePriorityVolatile(priority, priority | (scheduledUnload ? 536870912 : 1073741824)))) {
               if ((priority & -2147483648) != 0) {
                  if (this.dataUnloadCancellable != null) {
                     this.dataUnloadCancellable.cancel();
                  }

                  if (this.dataLoadTask != null) {
                     this.dataLoadTask.cancel();
                  }

                  return;
               }

               if (scheduledUnload) {
                  if (this.dataUnloadTask != null) {
                     this.dataUnloadTask.setPriority(Priority.getPriority(priority & 65535));
                  }
               } else {
                  MoonriseRegionFileIO.setPriority(this.world, this.chunkX, this.chunkZ, this.type, Priority.getPriority(priority & 65535));
               }

               failures++;

               for (int i = 0; i < failures; i++) {
                  ConcurrentUtil.backoff();
               }
            }
         }
      }
   }

   private final class ProcessOffMainTask implements Runnable {
      private CompoundTag data;
      private Throwable throwable;
      private final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOnMainTask schedule;

      public ProcessOffMainTask(final GenericDataLoadTask<OnMain, FinalCompletion>.ProcessOnMainTask schedule) {
         this.schedule = schedule;
      }

      @Override
      public void run() {
         if (GenericDataLoadTask.this.advanceStage(1L, this.schedule == null ? 3L : 2L)) {
            GenericDataLoadTask.TaskResult<OnMain, Throwable> newData = GenericDataLoadTask.this.runOffMain(this.data, this.throwable);
            if (GenericDataLoadTask.this.stageAndReferenceCount.get() != 4294967295L) {
               if (this.schedule != null) {
                  GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> syncComplete = GenericDataLoadTask.this.completeOnMainOffMain(
                     newData.left, newData.right
                  );
                  if (syncComplete != null) {
                     if (GenericDataLoadTask.this.advanceStage(2L, 3L)) {
                        GenericDataLoadTask.this.onComplete(syncComplete);
                     }

                     return;
                  }

                  this.schedule.data = newData.left;
                  this.schedule.throwable = newData.right;
                  GenericDataLoadTask.this.processOnMain.queue();
               } else {
                  GenericDataLoadTask.this.onComplete((GenericDataLoadTask.TaskResult<FinalCompletion, Throwable>)newData);
               }
            }
         }
      }
   }

   private final class ProcessOnMainTask implements Runnable {
      private OnMain data;
      private Throwable throwable;

      @Override
      public void run() {
         if (GenericDataLoadTask.this.advanceStage(2L, 3L)) {
            GenericDataLoadTask.TaskResult<FinalCompletion, Throwable> result = GenericDataLoadTask.this.runOnMain(this.data, this.throwable);
            GenericDataLoadTask.this.onComplete(result);
         }
      }
   }

   public record TaskResult<L, R>(L left, R right) {
   }
}
