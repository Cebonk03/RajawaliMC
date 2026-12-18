// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import java.lang.invoke.VarHandle;
import java.util.Map;
import org.slf4j.LoggerFactory;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import java.util.function.BiConsumer;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;

public abstract class GenericDataLoadTask<OnMain, FinalCompletion>
{
    private static final Logger LOGGER;
    protected static final CompoundTag CANCELLED_DATA;
    protected final AtomicLong stageAndReferenceCount;
    protected static final long STAGE_MASK = 4294967295L;
    protected static final long STAGE_CANCELLED = 4294967295L;
    protected static final long STAGE_NOT_STARTED = 0L;
    protected static final long STAGE_LOADING = 1L;
    protected static final long STAGE_PROCESSING = 2L;
    protected static final long STAGE_COMPLETED = 3L;
    protected final LoadDataFromDiskTask loadDataFromDiskTask;
    protected final PrioritisedExecutor.PrioritisedTask processOffMain;
    protected final PrioritisedExecutor.PrioritisedTask processOnMain;
    protected final ChunkTaskScheduler scheduler;
    protected final ServerLevel world;
    protected final int chunkX;
    protected final int chunkZ;
    protected final MoonriseRegionFileIO.RegionFileType type;
    
    public GenericDataLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final MoonriseRegionFileIO.RegionFileType type, final Priority priority) {
        this.stageAndReferenceCount = new AtomicLong(0L);
        this.scheduler = scheduler;
        this.world = world;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.type = type;
        ProcessOnMainTask mainTask;
        if (this.hasOnMain()) {
            mainTask = new ProcessOnMainTask();
            this.processOnMain = this.createOnMain(mainTask, priority);
        }
        else {
            mainTask = null;
            this.processOnMain = null;
        }
        ProcessOffMainTask offMainTask;
        if (this.hasOffMain()) {
            offMainTask = new ProcessOffMainTask(mainTask);
            this.processOffMain = this.createOffMain(offMainTask, priority);
        }
        else {
            offMainTask = null;
            this.processOffMain = null;
        }
        if (this.processOffMain == null && this.processOnMain == null) {
            throw new IllegalStateException("Illegal class implementation: " + this.getClass().getName() + ", should be able to schedule at least one task!");
        }
        this.loadDataFromDiskTask = new LoadDataFromDiskTask(world, chunkX, chunkZ, type, new DataLoadCallback(offMainTask, mainTask), priority);
    }
    
    protected abstract boolean hasOffMain();
    
    protected abstract boolean hasOnMain();
    
    protected abstract PrioritisedExecutor.PrioritisedTask createOffMain(final Runnable p0, final Priority p1);
    
    protected abstract PrioritisedExecutor.PrioritisedTask createOnMain(final Runnable p0, final Priority p1);
    
    protected abstract TaskResult<OnMain, Throwable> runOffMain(final CompoundTag p0, final Throwable p1);
    
    protected abstract TaskResult<FinalCompletion, Throwable> runOnMain(final OnMain p0, final Throwable p1);
    
    protected abstract void onComplete(final TaskResult<FinalCompletion, Throwable> p0);
    
    protected abstract TaskResult<FinalCompletion, Throwable> completeOnMainOffMain(final OnMain p0, final Throwable p1);
    
    @Override
    public String toString() {
        return "GenericDataLoadTask{class: " + this.getClass().getName() + ", world: " + WorldUtil.getWorldName(this.world) + ", chunk: (" + this.chunkX + "," + this.chunkZ + "), hashcode: " + System.identityHashCode(this) + ", priority: " + String.valueOf(this.getPriority()) + ", type: " + this.type.toString();
    }
    
    public Priority getPriority() {
        if (this.processOnMain != null) {
            return this.processOnMain.getPriority();
        }
        return this.processOffMain.getPriority();
    }
    
    public void lowerPriority(final Priority priority) {
        if (this.processOffMain != null) {
            this.processOffMain.lowerPriority(priority);
        }
        if (this.processOnMain != null) {
            this.processOnMain.lowerPriority(priority);
        }
    }
    
    public void setPriority(final Priority priority) {
        this.loadDataFromDiskTask.raisePriority(priority);
        if (this.processOffMain != null) {
            this.processOffMain.setPriority(priority);
        }
        if (this.processOnMain != null) {
            this.processOnMain.setPriority(priority);
        }
    }
    
    public void raisePriority(final Priority priority) {
        this.loadDataFromDiskTask.raisePriority(priority);
        if (this.processOffMain != null) {
            this.processOffMain.raisePriority(priority);
        }
        if (this.processOnMain != null) {
            this.processOnMain.raisePriority(priority);
        }
    }
    
    public boolean schedule(final boolean delay) {
        if (this.stageAndReferenceCount.get() != 0L || !this.stageAndReferenceCount.compareAndSet(0L, 4294967297L)) {
            int failures = 0;
            long curr = this.stageAndReferenceCount.get();
            while ((curr & 0xFFFFFFFFL) != 0xFFFFFFFFL && (curr & 0xFFFFFFFFL) != 0x3L) {
                if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, curr + 4294967296L))) {
                    return false;
                }
                ++failures;
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
            }
            return false;
        }
        if (!delay) {
            this.scheduleNow();
            return false;
        }
        return true;
    }
    
    public void scheduleNow() {
        this.loadDataFromDiskTask.schedule();
    }
    
    private boolean advanceStage(final long expect, final long to) {
        int failures = 0;
        long curr = this.stageAndReferenceCount.get();
        while ((curr & 0xFFFFFFFFL) == expect) {
            final long newVal = (curr & 0xFFFFFFFF00000000L) | to;
            if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, newVal))) {
                return true;
            }
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
        return false;
    }
    
    public boolean cancel() {
        int failures = 0;
        long curr = this.stageAndReferenceCount.get();
        while ((curr & 0xFFFFFFFFL) != 0x3L && (curr & 0xFFFFFFFFL) != 0xFFFFFFFFL) {
            if ((curr & 0xFFFFFFFFL) == 0x0L || (curr & 0xFFFFFFFF00000000L) == 0x100000000L) {
                final long newVal = 4294967295L;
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
            else {
                if ((curr & 0xFFFFFFFF00000000L) == 0x0L) {
                    throw new IllegalStateException("Reference count cannot be zero here");
                }
                final long newVal = curr - 4294967296L;
                if (curr == (curr = this.stageAndReferenceCount.compareAndExchange(curr, newVal))) {
                    return false;
                }
            }
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
        return false;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(GenericDataLoadTask.class);
        CANCELLED_DATA = new CompoundTag();
    }
    
    record TaskResult<L, R>(L left, R right) {}
    
    private final class DataLoadCallback implements BiConsumer<CompoundTag, Throwable>
    {
        private final ProcessOffMainTask offMainTask;
        private final ProcessOnMainTask onMainTask;
        
        public DataLoadCallback(final ProcessOffMainTask offMainTask, final ProcessOnMainTask onMainTask) {
            this.offMainTask = offMainTask;
            this.onMainTask = onMainTask;
        }
        
        @Override
        public void accept(final CompoundTag compoundTag, final Throwable throwable) {
            if (GenericDataLoadTask.this.stageAndReferenceCount.get() == 4294967295L) {
                return;
            }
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
            }
            catch (final Throwable thr2) {
                GenericDataLoadTask.LOGGER.error("Failed I/O callback for task: " + GenericDataLoadTask.this.toString(), thr2);
                GenericDataLoadTask.this.scheduler.unrecoverableChunkSystemFailure(GenericDataLoadTask.this.chunkX, GenericDataLoadTask.this.chunkZ, Map.of("Callback throwable", ChunkTaskScheduler.stringIfNull(throwable)), thr2);
            }
        }
    }
    
    private final class ProcessOffMainTask implements Runnable
    {
        private CompoundTag data;
        private Throwable throwable;
        private final ProcessOnMainTask schedule;
        
        public ProcessOffMainTask(final ProcessOnMainTask schedule) {
            this.schedule = schedule;
        }
        
        @Override
        public void run() {
            if (!GenericDataLoadTask.this.advanceStage(1L, (this.schedule == null) ? 3L : 2L)) {
                return;
            }
            final TaskResult<OnMain, Throwable> newData = GenericDataLoadTask.this.runOffMain(this.data, this.throwable);
            if (GenericDataLoadTask.this.stageAndReferenceCount.get() == 4294967295L) {
                return;
            }
            if (this.schedule != null) {
                final TaskResult<FinalCompletion, Throwable> syncComplete = GenericDataLoadTask.this.completeOnMainOffMain(newData.left, newData.right);
                if (syncComplete != null) {
                    if (GenericDataLoadTask.this.advanceStage(2L, 3L)) {
                        GenericDataLoadTask.this.onComplete(syncComplete);
                    }
                    return;
                }
                this.schedule.data = newData.left;
                this.schedule.throwable = newData.right;
                GenericDataLoadTask.this.processOnMain.queue();
            }
            else {
                GenericDataLoadTask.this.onComplete(newData);
            }
        }
    }
    
    private final class ProcessOnMainTask implements Runnable
    {
        private OnMain data;
        private Throwable throwable;
        
        @Override
        public void run() {
            if (!GenericDataLoadTask.this.advanceStage(2L, 3L)) {
                return;
            }
            final TaskResult<FinalCompletion, Throwable> result = GenericDataLoadTask.this.runOnMain(this.data, this.throwable);
            GenericDataLoadTask.this.onComplete(result);
        }
    }
    
    protected static final class LoadDataFromDiskTask
    {
        private volatile int priority;
        private static final VarHandle PRIORITY_HANDLE;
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
        private final AtomicBoolean scheduled;
        
        private final int getPriorityVolatile() {
            return LoadDataFromDiskTask.PRIORITY_HANDLE.getVolatile(this);
        }
        
        private final int compareAndExchangePriorityVolatile(final int expect, final int update) {
            return LoadDataFromDiskTask.PRIORITY_HANDLE.compareAndExchange(this, expect, update);
        }
        
        private final int getAndOrPriorityVolatile(final int val) {
            return LoadDataFromDiskTask.PRIORITY_HANDLE.getAndBitwiseOr(this, val);
        }
        
        private final void setPriorityPlain(final int val) {
            LoadDataFromDiskTask.PRIORITY_HANDLE.set(this, val);
        }
        
        public LoadDataFromDiskTask(final ServerLevel world, final int chunkX, final int chunkZ, final MoonriseRegionFileIO.RegionFileType type, final BiConsumer<CompoundTag, Throwable> onComplete, final Priority priority) {
            this.scheduled = new AtomicBoolean();
            if (!Priority.isValidPriority(priority)) {
                throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
            }
            this.world = world;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.type = type;
            this.onComplete = onComplete;
            this.setPriorityPlain(priority.priority);
        }
        
        private void complete(final CompoundTag data, final Throwable throwable) {
            try {
                this.onComplete.accept(data, throwable);
            }
            catch (final Throwable thr2) {
                this.world.moonrise$getChunkTaskScheduler().unrecoverableChunkSystemFailure(this.chunkX, this.chunkZ, Map.of("Completed throwable", ChunkTaskScheduler.stringIfNull(throwable), "Regionfile type", ChunkTaskScheduler.stringIfNull(this.type)), thr2);
            }
        }
        
        private boolean markExecuting() {
            return (this.getAndOrPriorityVolatile(Integer.MIN_VALUE) & Integer.MIN_VALUE) == 0x0;
        }
        
        private boolean isMarkedExecuted() {
            return (this.getPriorityVolatile() & Integer.MIN_VALUE) != 0x0;
        }
        
        public void lowerPriority(final Priority priority) {
            if (!Priority.isValidPriority(priority)) {
                throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
            }
            int failures = 0;
            int curr = this.getPriorityVolatile();
            while ((curr & Integer.MIN_VALUE) == 0x0) {
                if ((curr & 0x40000000) != 0x0) {
                    MoonriseRegionFileIO.lowerPriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
                    return;
                }
                if ((curr & 0x20000000) != 0x0 && this.dataUnloadTask != null) {
                    this.dataUnloadTask.lowerPriority(priority);
                }
                if (!priority.isHigherPriority(curr & 0xFFFF)) {
                    return;
                }
                if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | (curr & 0xFFFF0000)))) {
                    return;
                }
                ++failures;
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
            }
        }
        
        public void setPriority(final Priority priority) {
            if (!Priority.isValidPriority(priority)) {
                throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
            }
            int failures = 0;
            int curr = this.getPriorityVolatile();
            while ((curr & Integer.MIN_VALUE) == 0x0) {
                if ((curr & 0x40000000) != 0x0) {
                    MoonriseRegionFileIO.setPriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
                    return;
                }
                if ((curr & 0x20000000) != 0x0 && this.dataUnloadTask != null) {
                    this.dataUnloadTask.setPriority(priority);
                }
                if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | (curr & 0xFFFF0000)))) {
                    return;
                }
                ++failures;
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
            }
        }
        
        public void raisePriority(final Priority priority) {
            if (!Priority.isValidPriority(priority)) {
                throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
            }
            int failures = 0;
            int curr = this.getPriorityVolatile();
            while ((curr & Integer.MIN_VALUE) == 0x0) {
                if ((curr & 0x40000000) != 0x0) {
                    MoonriseRegionFileIO.raisePriority(this.world, this.chunkX, this.chunkZ, this.type, priority);
                    return;
                }
                if ((curr & 0x20000000) != 0x0 && this.dataUnloadTask != null) {
                    this.dataUnloadTask.raisePriority(priority);
                }
                if (!priority.isLowerPriority(curr & 0xFFFF)) {
                    return;
                }
                if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority | (curr & 0xFFFF0000)))) {
                    return;
                }
                ++failures;
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
            }
        }
        
        public void cancel() {
            if ((this.getAndOrPriorityVolatile(Integer.MIN_VALUE) & Integer.MIN_VALUE) != 0x0) {
                return;
            }
            if (this.dataUnloadCancellable != null) {
                this.dataUnloadCancellable.cancel();
            }
            if (this.dataLoadTask != null) {
                this.dataLoadTask.cancel();
            }
            this.complete(GenericDataLoadTask.CANCELLED_DATA, null);
        }
        
        public void schedule() {
            if (this.scheduled.getAndSet(true)) {
                throw new IllegalStateException("schedule() called twice");
            }
            final int priority = this.getPriorityVolatile();
            if ((priority & Integer.MIN_VALUE) != 0x0) {
                return;
            }
            final BiConsumer<CompoundTag, Throwable> consumer = (data, thr) -> {
                if (this.markExecuting()) {
                    this.complete(data, thr);
                }
                return;
            };
            final Priority initialPriority = Priority.getPriority(priority);
            boolean scheduledUnload = false;
            final NewChunkHolder holder = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(this.chunkX, this.chunkZ);
            if (holder != null) {
                final BiConsumer<CompoundTag, Throwable> unloadConsumer = (data, thr) -> {
                    if (data != null) {
                        consumer.accept(data, null);
                    }
                    else {
                        this.schedule(false, consumer, Priority.getPriority(this.getPriorityVolatile() & 0xFFFF));
                    }
                    return;
                };
                Cancellable unloadCancellable = null;
                CompoundTag syncComplete = null;
                final NewChunkHolder.UnloadTask unloadTask = holder.getUnloadTask(this.type);
                final CallbackCompletable<CompoundTag> unloadCompletable = (unloadTask == null) ? null : unloadTask.completable();
                if (unloadCompletable != null) {
                    unloadCancellable = unloadCompletable.addAsynchronousWaiter((BiConsumer)unloadConsumer);
                    if (unloadCancellable == null) {
                        syncComplete = (CompoundTag)unloadCompletable.getResult();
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
        
        private void schedule(final boolean scheduledUnload, final BiConsumer<CompoundTag, Throwable> consumer, final Priority initialPriority) {
            int priority = this.getPriorityVolatile();
            if ((priority & Integer.MIN_VALUE) != 0x0) {
                return;
            }
            if (!scheduledUnload) {
                this.dataLoadTask = MoonriseRegionFileIO.loadDataAsync(this.world, this.chunkX, this.chunkZ, this.type, consumer, initialPriority.isHigherPriority(Priority.NORMAL), initialPriority);
            }
            int failures = 0;
            while (priority != (priority = this.compareAndExchangePriorityVolatile(priority, priority | (scheduledUnload ? 536870912 : 1073741824)))) {
                if ((priority & Integer.MIN_VALUE) != 0x0) {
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
                        this.dataUnloadTask.setPriority(Priority.getPriority(priority & 0xFFFF));
                    }
                }
                else {
                    MoonriseRegionFileIO.setPriority(this.world, this.chunkX, this.chunkZ, this.type, Priority.getPriority(priority & 0xFFFF));
                }
                ++failures;
                for (int i = 0; i < failures; ++i) {
                    ConcurrentUtil.backoff();
                }
            }
        }
        
        static {
            PRIORITY_HANDLE = ConcurrentUtil.getVarHandle(LoadDataFromDiskTask.class, "priority", Integer.TYPE);
        }
    }
}
