// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.moonrise.patches.chunk_system.ChunkSystemConverters;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.ChunkPos;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.ProtoChunk;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.Map;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import java.lang.invoke.VarHandle;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import org.slf4j.LoggerFactory;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import net.minecraft.nbt.CompoundTag;
import java.util.function.Consumer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.level.chunk.ChunkAccess;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import org.slf4j.Logger;

public final class ChunkLoadTask extends ChunkProgressionTask
{
    private static final Logger LOGGER;
    private final NewChunkHolder chunkHolder;
    private final ChunkDataLoadTask loadTask;
    private volatile boolean cancelled;
    private NewChunkHolder.GenericDataLoadTaskCallback entityLoadTask;
    private NewChunkHolder.GenericDataLoadTaskCallback poiLoadTask;
    private GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> loadResult;
    private final AtomicInteger taskCountToComplete;
    private boolean scheduled;
    
    public ChunkLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final NewChunkHolder chunkHolder, final Priority priority) {
        super(scheduler, world, chunkX, chunkZ);
        this.taskCountToComplete = new AtomicInteger(3);
        this.chunkHolder = chunkHolder;
        ((CallbackDataLoadTask<OnMain, ChunkAccess>)(this.loadTask = new ChunkDataLoadTask(scheduler, world, chunkX, chunkZ, priority))).addCallback(result -> {
            this.loadResult = result;
            this.tryCompleteLoad();
        });
    }
    
    private void tryCompleteLoad() {
        final int count = this.taskCountToComplete.decrementAndGet();
        if (count == 0) {
            final GenericDataLoadTask.TaskResult<ChunkAccess, Throwable> result = this.cancelled ? null : this.loadResult;
            this.complete((result == null) ? null : result.left(), (result == null) ? null : result.right());
        }
        else if (count < 0) {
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
        final Consumer<GenericDataLoadTask.TaskResult<?, ?>> scheduleLoadTask = result -> this.tryCompleteLoad();
        final ReentrantAreaLock.Node schedulingLock = super.scheduler.schedulingLockArea.lock(super.chunkX, super.chunkZ);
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
                entityLoadTask = this.chunkHolder.getOrLoadEntityData((Consumer<GenericDataLoadTask.TaskResult<CompoundTag, Throwable>>)scheduleLoadTask);
            }
            else {
                entityLoadTask = null;
                this.tryCompleteLoad();
            }
            if (!this.chunkHolder.isPoiChunkLoaded()) {
                poiLoadTask = this.chunkHolder.getOrLoadPoiData((Consumer<GenericDataLoadTask.TaskResult<PoiChunk, Throwable>>)scheduleLoadTask);
            }
            else {
                poiLoadTask = null;
                this.tryCompleteLoad();
            }
            this.entityLoadTask = entityLoadTask;
            this.poiLoadTask = poiLoadTask;
        }
        finally {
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
        final ReentrantAreaLock.Node schedulingLock = super.scheduler.schedulingLockArea.lock(super.chunkX, super.chunkZ);
        boolean scheduled;
        try {
            scheduled = this.scheduled;
            this.cancelled = true;
        }
        finally {
            super.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
        if (scheduled) {
            if (this.entityLoadTask != null && this.entityLoadTask.cancel()) {
                this.tryCompleteLoad();
            }
            if (this.poiLoadTask != null && this.poiLoadTask.cancel()) {
                this.tryCompleteLoad();
            }
        }
        else {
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
    public void lowerPriority(final Priority priority) {
        final EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
        if (entityLoad != null) {
            entityLoad.lowerPriority(priority);
        }
        final PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
        if (poiLoad != null) {
            poiLoad.lowerPriority(priority);
        }
        this.loadTask.lowerPriority(priority);
    }
    
    @Override
    public void setPriority(final Priority priority) {
        final EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
        if (entityLoad != null) {
            entityLoad.setPriority(priority);
        }
        final PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
        if (poiLoad != null) {
            poiLoad.setPriority(priority);
        }
        this.loadTask.setPriority(priority);
    }
    
    @Override
    public void raisePriority(final Priority priority) {
        final EntityDataLoadTask entityLoad = this.chunkHolder.getEntityDataLoadTask();
        if (entityLoad != null) {
            entityLoad.raisePriority(priority);
        }
        final PoiDataLoadTask poiLoad = this.chunkHolder.getPoiDataLoadTask();
        if (poiLoad != null) {
            poiLoad.raisePriority(priority);
        }
        this.loadTask.raisePriority(priority);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(ChunkLoadTask.class);
    }
    
    protected abstract static class CallbackDataLoadTask<OnMain, FinalCompletion> extends GenericDataLoadTask<OnMain, FinalCompletion>
    {
        private TaskResult<FinalCompletion, Throwable> result;
        private final MultiThreadedQueue<Consumer<TaskResult<FinalCompletion, Throwable>>> waiters;
        protected volatile boolean completed;
        protected static final VarHandle COMPLETED_HANDLE;
        
        protected CallbackDataLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final MoonriseRegionFileIO.RegionFileType type, final Priority priority) {
            super(scheduler, world, chunkX, chunkZ, type, priority);
            this.waiters = new MultiThreadedQueue<Consumer<TaskResult<FinalCompletion, Throwable>>>();
        }
        
        public void addCallback(final Consumer<TaskResult<FinalCompletion, Throwable>> consumer) {
            if (!this.waiters.add(consumer)) {
                try {
                    consumer.accept(this.result);
                }
                catch (final Throwable throwable) {
                    super.scheduler.unrecoverableChunkSystemFailure(super.chunkX, super.chunkZ, Map.of("Consumer", ChunkTaskScheduler.stringIfNull(consumer), "Completed throwable", ChunkTaskScheduler.stringIfNull(this.result.right()), "CallbackDataLoadTask impl", this.getClass().getName()), throwable);
                }
            }
        }
        
        @Override
        protected void onComplete(final TaskResult<FinalCompletion, Throwable> result) {
            if (CallbackDataLoadTask.COMPLETED_HANDLE.getAndSet(this, true)) {
                throw new IllegalStateException("Already completed");
            }
            this.result = result;
            Consumer<TaskResult<FinalCompletion, Throwable>> consumer;
            while ((consumer = this.waiters.pollOrBlockAdds()) != null) {
                try {
                    consumer.accept(result);
                    continue;
                }
                catch (final Throwable throwable) {
                    super.scheduler.unrecoverableChunkSystemFailure(super.chunkX, super.chunkZ, Map.of("Consumer", ChunkTaskScheduler.stringIfNull(consumer), "Completed throwable", ChunkTaskScheduler.stringIfNull(result.right()), "CallbackDataLoadTask impl", this.getClass().getName()), throwable);
                    return;
                }
                break;
            }
        }
        
        static {
            COMPLETED_HANDLE = ConcurrentUtil.getVarHandle(CallbackDataLoadTask.class, "completed", Boolean.TYPE);
        }
    }
    
    record ReadChunk(ProtoChunk protoChunk, SerializableChunkData chunkData) {}
    
    private static final class ChunkDataLoadTask extends CallbackDataLoadTask<ReadChunk, ChunkAccess>
    {
        private ChunkDataLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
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
        protected PrioritisedExecutor.PrioritisedTask createOffMain(final Runnable run, final Priority priority) {
            return super.scheduler.loadExecutor.createTask(run, priority);
        }
        
        @Override
        protected PrioritisedExecutor.PrioritisedTask createOnMain(final Runnable run, final Priority priority) {
            return super.scheduler.createChunkTask(super.chunkX, super.chunkZ, run, priority);
        }
        
        @Override
        protected TaskResult<ChunkAccess, Throwable> completeOnMainOffMain(final ReadChunk data, final Throwable throwable) {
            if (throwable != null) {
                return new TaskResult<ChunkAccess, Throwable>(null, throwable);
            }
            if (data == null || data.protoChunk() == null) {
                return new TaskResult<ChunkAccess, Throwable>(this.getEmptyChunk(), null);
            }
            if (!PlatformHooks.get().hasMainChunkLoadHook()) {
                return new TaskResult<ChunkAccess, Throwable>(data.protoChunk(), null);
            }
            return null;
        }
        
        private ProtoChunk getEmptyChunk() {
            return new ProtoChunk(new ChunkPos(super.chunkX, super.chunkZ), UpgradeData.EMPTY, super.world, super.world.palettedContainerFactory(), null);
        }
        
        @Override
        protected TaskResult<ReadChunk, Throwable> runOffMain(final CompoundTag data, final Throwable throwable) {
            if (throwable != null) {
                ChunkLoadTask.LOGGER.error("Failed to load chunk data for task: " + this.toString() + ", chunk data will be lost", throwable);
                return new TaskResult<ReadChunk, Throwable>(null, null);
            }
            if (data == null) {
                return new TaskResult<ReadChunk, Throwable>(null, null);
            }
            try {
                final CompoundTag converted = super.world.getChunkSource().chunkMap.upgradeChunkTag(data);
                final SerializableChunkData chunkData = SerializableChunkData.parse(super.world, super.world.palettedContainerFactory(), converted);
                if (chunkData == null) {
                    ChunkLoadTask.LOGGER.error("Deserialized chunk for task: " + this.toString() + " produced null, chunk data will be lost?");
                }
                final ProtoChunk chunk = (chunkData == null) ? null : chunkData.read(super.world, super.world.getPoiManager(), super.world.getChunkSource().chunkMap.storageInfo(), new ChunkPos(super.chunkX, super.chunkZ));
                return new TaskResult<ReadChunk, Throwable>(new ReadChunk(chunk, chunkData), null);
            }
            catch (final Throwable thr2) {
                ChunkLoadTask.LOGGER.error("Failed to parse chunk data for task: " + this.toString() + ", chunk data will be lost", thr2);
                return new TaskResult<ReadChunk, Throwable>(null, null);
            }
        }
        
        @Override
        protected TaskResult<ChunkAccess, Throwable> runOnMain(final ReadChunk data, final Throwable throwable) {
            PlatformHooks.get().mainChunkLoad(data.protoChunk(), data.chunkData());
            return new TaskResult<ChunkAccess, Throwable>(data.protoChunk(), null);
        }
    }
    
    public static final class PoiDataLoadTask extends CallbackDataLoadTask<PoiChunk, PoiChunk>
    {
        public PoiDataLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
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
        protected PrioritisedExecutor.PrioritisedTask createOffMain(final Runnable run, final Priority priority) {
            return super.scheduler.loadExecutor.createTask(run, priority);
        }
        
        @Override
        protected PrioritisedExecutor.PrioritisedTask createOnMain(final Runnable run, final Priority priority) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected TaskResult<PoiChunk, Throwable> completeOnMainOffMain(final PoiChunk data, final Throwable throwable) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected TaskResult<PoiChunk, Throwable> runOffMain(final CompoundTag data, final Throwable throwable) {
            if (throwable != null) {
                ChunkLoadTask.LOGGER.error("Failed to load poi data for task: " + this.toString() + ", poi data will be lost", throwable);
                return new TaskResult<PoiChunk, Throwable>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
            }
            if (data == null || data.isEmpty()) {
                return new TaskResult<PoiChunk, Throwable>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
            }
            try {
                final CompoundTag converted = ChunkSystemConverters.convertPoiCompoundTag(data, super.world);
                return new TaskResult<PoiChunk, Throwable>(PoiChunk.parse(super.world, super.chunkX, super.chunkZ, converted), null);
            }
            catch (final Throwable thr2) {
                ChunkLoadTask.LOGGER.error("Failed to run parse poi data for task: " + this.toString() + ", poi data will be lost", thr2);
                return new TaskResult<PoiChunk, Throwable>(PoiChunk.empty(super.world, super.chunkX, super.chunkZ), null);
            }
        }
        
        @Override
        protected TaskResult<PoiChunk, Throwable> runOnMain(final PoiChunk data, final Throwable throwable) {
            throw new UnsupportedOperationException();
        }
    }
    
    public static final class EntityDataLoadTask extends CallbackDataLoadTask<CompoundTag, CompoundTag>
    {
        public EntityDataLoadTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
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
        protected PrioritisedExecutor.PrioritisedTask createOffMain(final Runnable run, final Priority priority) {
            return super.scheduler.loadExecutor.createTask(run, priority);
        }
        
        @Override
        protected PrioritisedExecutor.PrioritisedTask createOnMain(final Runnable run, final Priority priority) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected TaskResult<CompoundTag, Throwable> completeOnMainOffMain(final CompoundTag data, final Throwable throwable) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        protected TaskResult<CompoundTag, Throwable> runOffMain(final CompoundTag data, final Throwable throwable) {
            if (throwable != null) {
                ChunkLoadTask.LOGGER.error("Failed to load entity data for task: " + this.toString() + ", entity data will be lost", throwable);
                return new TaskResult<CompoundTag, Throwable>(null, null);
            }
            if (data == null || data.isEmpty()) {
                return new TaskResult<CompoundTag, Throwable>(null, null);
            }
            try {
                return new TaskResult<CompoundTag, Throwable>(ChunkSystemConverters.convertEntityChunkCompoundTag(data, super.world), null);
            }
            catch (final Throwable thr2) {
                ChunkLoadTask.LOGGER.error("Failed to run converters for entity data for task: " + this.toString() + ", entity data will be lost", thr2);
                return new TaskResult<CompoundTag, Throwable>(null, thr2);
            }
        }
        
        @Override
        protected TaskResult<CompoundTag, Throwable> runOnMain(final CompoundTag data, final Throwable throwable) {
            throw new UnsupportedOperationException();
        }
    }
}
