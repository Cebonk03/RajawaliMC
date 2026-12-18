// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import org.slf4j.LoggerFactory;
import java.util.Objects;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonNull;
import com.google.gson.JsonElement;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import com.universeprojects.config.UniverseConfig;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.moonrise.common.misc.LazyRunnable;
import ca.spottedleaf.concurrentutil.completable.Completable;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.LevelHeightAccessor;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.server.level.ChunkLevel;
import java.util.ArrayList;
import java.util.Iterator;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.GenericDataLoadTask;
import net.minecraft.world.entity.Entity;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import net.minecraft.world.level.ChunkPos;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ChunkHolder;
import ca.spottedleaf.concurrentutil.util.Priority;
import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import java.lang.invoke.VarHandle;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import java.util.List;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkLoadTask;
import net.minecraft.nbt.CompoundTag;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import org.slf4j.Logger;

public final class NewChunkHolder
{
    private static final Logger LOGGER;
    public final ChunkData holderData;
    public final ServerLevel world;
    public final int chunkX;
    public final int chunkZ;
    public final ChunkTaskScheduler scheduler;
    private ChunkEntitySlices entityChunk;
    private CompoundTag pendingEntityChunk;
    private static final CompoundTag EMPTY_ENTITY_CHUNK;
    private ChunkLoadTask.EntityDataLoadTask entityDataLoadTask;
    private List<GenericDataLoadTaskCallback> entityDataLoadTaskWaiters;
    private PoiChunk poiChunk;
    private ChunkLoadTask.PoiDataLoadTask poiDataLoadTask;
    private List<GenericDataLoadTaskCallback> poiDataLoadTaskWaiters;
    private ChunkAccess currentChunk;
    private ChunkStatus currentGenStatus;
    private static final ChunkStatus[] ALL_STATUSES;
    private static final VarHandle CHUNK_COMPLETION_ARRAY_HANDLE;
    private final ChunkCompletion[] chunkCompletions;
    private volatile ChunkCompletion lastChunkCompletion;
    private ChunkStatus requestedGenStatus;
    private ChunkProgressionTask generationTask;
    private ChunkStatus generationTaskStatus;
    private final ReferenceLinkedOpenHashSet<NewChunkHolder> neighboursBlockingGenTask;
    private final Reference2ObjectLinkedOpenHashMap<NewChunkHolder, ChunkStatus> neighboursWaitingForUs;
    private Priority priority;
    private boolean priorityLocked;
    private Priority neighbourRequestedPriority;
    private ChunkStatus failedGenStatus;
    private Throwable genTaskException;
    private Thread genTaskFailedThread;
    private boolean failedLightUpdate;
    private int oldTicketLevel;
    private int currentTicketLevel;
    public final ChunkHolder vanillaChunkHolder;
    private int totalNeighboursUsingThisChunk;
    private boolean unloaded;
    private boolean inUnloadQueue;
    private UnloadTask chunkDataUnload;
    private UnloadTask entityDataUnload;
    private UnloadTask poiDataUnload;
    private UnloadState unloadState;
    static final int NEIGHBOUR_RADIUS = 2;
    private long fullNeighbourChunksLoadedBitset;
    private static final long CHUNK_LOADED_MASK_RAD0;
    private static final long CHUNK_LOADED_MASK_RAD1;
    private static final long CHUNK_LOADED_MASK_RAD2;
    private FullChunkStatus pendingFullChunkStatus;
    private FullChunkStatus currentFullChunkStatus;
    private boolean processingFullStatus;
    private final Reference2ObjectOpenHashMap<ChunkStatus, List<Consumer<ChunkAccess>>> statusWaiters;
    private final Reference2ObjectOpenHashMap<FullChunkStatus, List<Consumer<LevelChunk>>> fullStatusWaiters;
    public long lastAutoSave;
    private static final MoonriseRegionFileIO.RegionFileType[] REGION_FILE_TYPES;
    private boolean lastEntitySaveNull;
    private boolean lastPoiSaveNull;
    
    ChunkEntitySlices loadInEntityChunk(final boolean transientChunk) {
        TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot sync load entity data off-main");
        final ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
        ChunkEntitySlices ret;
        CompoundTag entityChunk;
        try {
            if (this.entityChunk != null && (transientChunk || !this.entityChunk.isTransient())) {
                return this.entityChunk;
            }
            final CompoundTag pendingEntityChunk = this.pendingEntityChunk;
            if (!transientChunk && pendingEntityChunk == null) {
                throw new IllegalStateException("Must load entity data from disk before loading in the entity chunk!");
            }
            if (this.entityChunk == null) {
                final ChunkEntitySlices entityChunk2 = new ChunkEntitySlices(this.world, this.chunkX, this.chunkZ, this.getChunkStatus(), this.holderData, WorldUtil.getMinSection(this.world), WorldUtil.getMaxSection(this.world));
                this.entityChunk = entityChunk2;
                ret = entityChunk2;
                ret.setTransient(transientChunk);
                this.world.moonrise$getEntityLookup().entitySectionLoad(this.chunkX, this.chunkZ, ret);
            }
            else {
                ret = this.entityChunk;
                this.entityChunk.setTransient(false);
            }
            if (!transientChunk) {
                this.pendingEntityChunk = null;
                entityChunk = ((pendingEntityChunk == NewChunkHolder.EMPTY_ENTITY_CHUNK) ? null : pendingEntityChunk);
            }
            else {
                entityChunk = null;
            }
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
        if (!transientChunk && entityChunk != null) {
            final ChunkPos pos = new ChunkPos(this.chunkX, this.chunkZ);
            final List<Entity> entities = ChunkEntitySlices.readEntities(this.world, pos, entityChunk);
            this.world.moonrise$getEntityLookup().addEntityChunkEntities(entities, pos);
        }
        return ret;
    }
    
    public ChunkLoadTask.EntityDataLoadTask getEntityDataLoadTask() {
        return this.entityDataLoadTask;
    }
    
    public boolean isEntityChunkNBTLoaded() {
        return (this.entityChunk != null && !this.entityChunk.isTransient()) || this.pendingEntityChunk != null;
    }
    
    private void completeEntityLoad(final GenericDataLoadTask.TaskResult<CompoundTag, Throwable> result) {
        ChunkLoadTask.EntityDataLoadTask entityDataLoadTask = null;
        boolean scheduleEntityTask = false;
        ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
        List<GenericDataLoadTaskCallback> completeWaiters;
        try {
            final List<GenericDataLoadTaskCallback> waiters = this.entityDataLoadTaskWaiters;
            this.entityDataLoadTask = null;
            if (result != null) {
                this.entityDataLoadTaskWaiters = null;
                this.pendingEntityChunk = ((result.left() == null) ? NewChunkHolder.EMPTY_ENTITY_CHUNK : result.left());
                if (result.right() != null) {
                    NewChunkHolder.LOGGER.error("Unhandled entity data load exception, data data will be lost: ", result.right());
                }
                for (final GenericDataLoadTaskCallback callback : waiters) {
                    callback.markCompleted();
                }
                completeWaiters = waiters;
            }
            else {
                completeWaiters = null;
                if (waiters.isEmpty()) {
                    this.entityDataLoadTaskWaiters = null;
                }
                else {
                    final ChunkLoadTask.EntityDataLoadTask entityDataLoadTask2 = new ChunkLoadTask.EntityDataLoadTask(this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL));
                    this.entityDataLoadTask = entityDataLoadTask2;
                    entityDataLoadTask = entityDataLoadTask2;
                    entityDataLoadTask.addCallback();
                    for (final GenericDataLoadTaskCallback callback : waiters) {
                        scheduleEntityTask |= entityDataLoadTask.schedule(true);
                    }
                }
            }
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
        if (scheduleEntityTask) {
            entityDataLoadTask.scheduleNow();
        }
        if (completeWaiters != null) {
            for (final GenericDataLoadTaskCallback callback2 : completeWaiters) {
                callback2.acceptCompleted(result);
            }
        }
        schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
        try {
            this.checkUnload();
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
    }
    
    public GenericDataLoadTaskCallback getOrLoadEntityData(final Consumer<GenericDataLoadTask.TaskResult<CompoundTag, Throwable>> consumer) {
        if (this.isEntityChunkNBTLoaded()) {
            throw new IllegalStateException("Cannot load entity data, it is already loaded");
        }
        if (!this.scheduler.schedulingLockArea.isHeldByCurrentThread(this.chunkX, this.chunkZ)) {
            throw new IllegalStateException("Must hold scheduling lock");
        }
        final GenericDataLoadTaskCallback ret = new EntityDataLoadTaskCallback((Consumer<GenericDataLoadTask.TaskResult<?, Throwable>>)consumer, this);
        if (this.entityDataLoadTask == null) {
            (this.entityDataLoadTask = new ChunkLoadTask.EntityDataLoadTask(this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL))).addCallback();
            this.entityDataLoadTaskWaiters = new ArrayList<GenericDataLoadTaskCallback>();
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
    
    private void completePoiLoad(final GenericDataLoadTask.TaskResult<PoiChunk, Throwable> result) {
        ChunkLoadTask.PoiDataLoadTask poiDataLoadTask = null;
        boolean schedulePoiTask = false;
        ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
        List<GenericDataLoadTaskCallback> completeWaiters;
        try {
            final List<GenericDataLoadTaskCallback> waiters = this.poiDataLoadTaskWaiters;
            this.poiDataLoadTask = null;
            if (result != null) {
                this.poiDataLoadTaskWaiters = null;
                this.poiChunk = result.left();
                if (result.right() != null) {
                    NewChunkHolder.LOGGER.error("Unhandled poi load exception, poi data will be lost: ", result.right());
                }
                for (final GenericDataLoadTaskCallback callback : waiters) {
                    callback.markCompleted();
                }
                completeWaiters = waiters;
            }
            else {
                completeWaiters = null;
                if (waiters.isEmpty()) {
                    this.poiDataLoadTaskWaiters = null;
                }
                else {
                    final ChunkLoadTask.PoiDataLoadTask poiDataLoadTask2 = new ChunkLoadTask.PoiDataLoadTask(this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL));
                    this.poiDataLoadTask = poiDataLoadTask2;
                    poiDataLoadTask = poiDataLoadTask2;
                    poiDataLoadTask.addCallback();
                    for (final GenericDataLoadTaskCallback callback : waiters) {
                        schedulePoiTask |= poiDataLoadTask.schedule(true);
                    }
                }
            }
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
        if (schedulePoiTask) {
            poiDataLoadTask.scheduleNow();
        }
        if (completeWaiters != null) {
            for (final GenericDataLoadTaskCallback callback2 : completeWaiters) {
                callback2.acceptCompleted(result);
            }
        }
        schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
        try {
            this.checkUnload();
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
    }
    
    public GenericDataLoadTaskCallback getOrLoadPoiData(final Consumer<GenericDataLoadTask.TaskResult<PoiChunk, Throwable>> consumer) {
        if (this.isPoiChunkLoaded()) {
            throw new IllegalStateException("Cannot load poi data, it is already loaded");
        }
        if (!this.scheduler.schedulingLockArea.isHeldByCurrentThread(this.chunkX, this.chunkZ)) {
            throw new IllegalStateException("Must hold scheduling lock");
        }
        final GenericDataLoadTaskCallback ret = new PoiDataLoadTaskCallback((Consumer<GenericDataLoadTask.TaskResult<?, Throwable>>)consumer, this);
        if (this.poiDataLoadTask == null) {
            (this.poiDataLoadTask = new ChunkLoadTask.PoiDataLoadTask(this.scheduler, this.world, this.chunkX, this.chunkZ, this.getEffectivePriority(Priority.NORMAL))).addCallback();
            this.poiDataLoadTaskWaiters = new ArrayList<GenericDataLoadTaskCallback>();
        }
        this.poiDataLoadTaskWaiters.add(ret);
        if (this.poiDataLoadTask.schedule(true)) {
            ret.schedule = this.poiDataLoadTask;
        }
        this.checkUnload();
        return ret;
    }
    
    public ChunkCompletion getLastChunkCompletion() {
        return this.lastChunkCompletion;
    }
    
    public ChunkAccess getChunkIfPresentUnchecked(final ChunkStatus status) {
        final ChunkCompletion completion = NewChunkHolder.CHUNK_COMPLETION_ARRAY_HANDLE.getVolatile(this.chunkCompletions, status.getIndex());
        return (completion == null) ? null : completion.chunk;
    }
    
    public ChunkAccess getChunkIfPresent(final ChunkStatus status) {
        final ChunkStatus maxStatus = ChunkLevel.generationStatus(this.getTicketLevel());
        if (maxStatus == null || status.isAfter(maxStatus)) {
            return null;
        }
        return this.getChunkIfPresentUnchecked(status);
    }
    
    public void replaceProtoChunk(final ImposterProtoChunk imposterProtoChunk) {
        for (int i = 0, max = ChunkStatus.FULL.getIndex(); i < max; ++i) {
            NewChunkHolder.CHUNK_COMPLETION_ARRAY_HANDLE.setVolatile(this.chunkCompletions, i, new ChunkCompletion(imposterProtoChunk, NewChunkHolder.ALL_STATUSES[i]));
        }
    }
    
    public void addGenerationBlockingNeighbour(final NewChunkHolder neighbour) {
        this.neighboursBlockingGenTask.add(neighbour);
    }
    
    public void addWaitingNeighbour(final NewChunkHolder neighbour, final ChunkStatus requiredStatus) {
        final boolean wasEmpty = this.neighboursWaitingForUs.isEmpty();
        this.neighboursWaitingForUs.put((Object)neighbour, (Object)requiredStatus);
        if (wasEmpty) {
            this.checkUnload();
        }
    }
    
    public Priority getEffectivePriority(final Priority dfl) {
        final Priority neighbour = this.neighbourRequestedPriority;
        final Priority us = this.priority;
        if (neighbour == null) {
            return (us == null) ? dfl : us;
        }
        if (us == null) {
            return neighbour;
        }
        return Priority.max(us, neighbour);
    }
    
    private void recalculateNeighbourRequestedPriority() {
        if (this.neighboursWaitingForUs.isEmpty()) {
            this.neighbourRequestedPriority = null;
            return;
        }
        Priority max = null;
        for (final NewChunkHolder holder : this.neighboursWaitingForUs.keySet()) {
            final Priority neighbourPriority = holder.getEffectivePriority(null);
            if (neighbourPriority != null && (max == null || neighbourPriority.isHigherPriority(max))) {
                max = neighbourPriority;
            }
        }
        final Priority current = this.getEffectivePriority(Priority.NORMAL);
        this.neighbourRequestedPriority = max;
        final Priority next = this.getEffectivePriority(Priority.NORMAL);
        if (current == next) {
            return;
        }
        if (this.generationTask != null) {
            this.generationTask.setPriority(next);
        }
        this.recalculateNeighbourPriorities();
    }
    
    public void recalculateNeighbourPriorities() {
        for (final NewChunkHolder holder : this.neighboursBlockingGenTask) {
            holder.recalculateNeighbourRequestedPriority();
        }
    }
    
    public void raisePriority(final Priority priority) {
        if (this.priority != null && this.priority.isHigherOrEqualPriority(priority)) {
            return;
        }
        this.setPriority(priority);
    }
    
    private void lockPriority() {
        this.priority = null;
        this.priorityLocked = true;
    }
    
    public void setPriority(final Priority priority) {
        if (this.priorityLocked) {
            return;
        }
        final Priority old = this.getEffectivePriority(null);
        this.priority = priority;
        final Priority newPriority = this.getEffectivePriority(Priority.NORMAL);
        if (old != newPriority && this.generationTask != null) {
            this.generationTask.setPriority(newPriority);
        }
        this.recalculateNeighbourPriorities();
    }
    
    public void lowerPriority(final Priority priority) {
        if (this.priority != null && this.priority.isLowerOrEqualPriority(priority)) {
            return;
        }
        this.setPriority(priority);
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
    
    public NewChunkHolder(final ServerLevel world, final int chunkX, final int chunkZ, final ChunkTaskScheduler scheduler) {
        this.chunkCompletions = new ChunkCompletion[NewChunkHolder.ALL_STATUSES.length];
        this.neighboursBlockingGenTask = new ReferenceLinkedOpenHashSet<NewChunkHolder>(4);
        this.neighboursWaitingForUs = (Reference2ObjectLinkedOpenHashMap<NewChunkHolder, ChunkStatus>)new Reference2ObjectLinkedOpenHashMap();
        this.priority = null;
        this.neighbourRequestedPriority = null;
        this.oldTicketLevel = ChunkHolderManager.MAX_TICKET_LEVEL + 1;
        this.currentTicketLevel = ChunkHolderManager.MAX_TICKET_LEVEL + 1;
        this.totalNeighboursUsingThisChunk = 0;
        this.inUnloadQueue = false;
        this.pendingFullChunkStatus = FullChunkStatus.INACCESSIBLE;
        this.currentFullChunkStatus = FullChunkStatus.INACCESSIBLE;
        this.processingFullStatus = false;
        this.statusWaiters = new Reference2ObjectOpenHashMap<ChunkStatus, List<Consumer<ChunkAccess>>>();
        this.fullStatusWaiters = new Reference2ObjectOpenHashMap<FullChunkStatus, List<Consumer<LevelChunk>>>();
        this.world = world;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.scheduler = scheduler;
        (this.vanillaChunkHolder = new ChunkHolder(new ChunkPos(chunkX, chunkZ), ChunkHolderManager.MAX_TICKET_LEVEL, world, world.getLightEngine(), null, world.getChunkSource().chunkMap)).moonrise$setRealChunkHolder(this);
        this.holderData = this.world.moonrise$requestChunkData(CoordinateUtils.getChunkKey(chunkX, chunkZ));
    }
    
    public ChunkAccess getCurrentChunk() {
        return this.currentChunk;
    }
    
    int getCurrentTicketLevel() {
        return this.currentTicketLevel;
    }
    
    void updateTicketLevel(final int toLevel) {
        this.currentTicketLevel = toLevel;
    }
    
    public void addNeighbourUsingChunk() {
        final int now = ++this.totalNeighboursUsingThisChunk;
        if (now == 1) {
            this.checkUnload();
        }
    }
    
    public void removeNeighbourUsingChunk() {
        final int totalNeighboursUsingThisChunk = this.totalNeighboursUsingThisChunk - 1;
        this.totalNeighboursUsingThisChunk = totalNeighboursUsingThisChunk;
        final int now = totalNeighboursUsingThisChunk;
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
        }
        if (this.totalNeighboursUsingThisChunk != 0) {
            return "neighbours_generating";
        }
        if (!this.neighboursWaitingForUs.isEmpty()) {
            return "neighbours_waiting";
        }
        if (this.getChunkStatus() != FullChunkStatus.INACCESSIBLE) {
            return "fullchunkstatus";
        }
        if (this.generationTask != null) {
            return "generating";
        }
        if (this.requestedGenStatus != null) {
            return "requested_generation";
        }
        if (this.entityDataLoadTask != null) {
            return "entity_data_requested";
        }
        if (this.poiDataLoadTask != null) {
            return "poi_data_requested";
        }
        if (this.entityDataUnload != null) {
            return "entity_serialization";
        }
        if (this.poiDataUnload != null) {
            return "poi_serialization";
        }
        if (this.chunkDataUnload != null) {
            return "chunk_serialization";
        }
        return null;
    }
    
    void onUnload() {
        this.unloaded = true;
        this.world.moonrise$releaseChunkData(CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ));
    }
    
    void removeFromUnloadQueue() {
        this.inUnloadQueue = false;
    }
    
    private void checkUnload() {
        if (this.unloaded) {
            return;
        }
        if (this.isSafeToUnload() == null) {
            if (!this.inUnloadQueue) {
                this.inUnloadQueue = true;
                this.scheduler.chunkHolderManager.unloadQueue.addChunk(this.chunkX, this.chunkZ);
            }
        }
        else if (this.inUnloadQueue) {
            this.inUnloadQueue = false;
            this.scheduler.chunkHolderManager.unloadQueue.removeChunk(this.chunkX, this.chunkZ);
        }
    }
    
    public UnloadTask getUnloadTask(final MoonriseRegionFileIO.RegionFileType type) {
        switch (type) {
            case CHUNK_DATA: {
                return this.chunkDataUnload;
            }
            case ENTITY_DATA: {
                return this.entityDataUnload;
            }
            case POI_DATA: {
                return this.poiDataUnload;
            }
            default: {
                throw new IllegalStateException("Unknown regionfile type " + String.valueOf(type));
            }
        }
    }
    
    private void asyncCompleteUnloadTask(final MoonriseRegionFileIO.RegionFileType type, final Completable<CompoundTag> writeCompletable) {
        final UnloadTask task = this.getUnloadTask(type);
        if (writeCompletable == null) {
            task.completable().complete((Object)null);
        }
        else {
            writeCompletable.whenComplete((write, thr) -> task.completable().complete((Object)write));
        }
    }
    
    UnloadState unloadStage1() {
        final ChunkAccess chunk = this.currentChunk;
        final ChunkEntitySlices entityChunk = this.entityChunk;
        final PoiChunk poiChunk = this.poiChunk;
        this.currentChunk = null;
        this.currentGenStatus = null;
        for (int i = 0; i < this.chunkCompletions.length; ++i) {
            NewChunkHolder.CHUNK_COMPLETION_ARRAY_HANDLE.setRelease(this.chunkCompletions, i, (ChunkCompletion)null);
        }
        this.lastChunkCompletion = null;
        this.entityChunk = null;
        this.pendingEntityChunk = null;
        this.poiChunk = null;
        this.priorityLocked = false;
        if (chunk != null) {
            final LazyRunnable toRun = new LazyRunnable();
            this.chunkDataUnload = new UnloadTask((CallbackCompletable<CompoundTag>)new CallbackCompletable(), this.scheduler.saveExecutor.createTask(toRun), toRun);
        }
        if (poiChunk != null) {
            this.poiDataUnload = new UnloadTask((CallbackCompletable<CompoundTag>)new CallbackCompletable(), null, null);
        }
        if (entityChunk != null) {
            this.entityDataUnload = new UnloadTask((CallbackCompletable<CompoundTag>)new CallbackCompletable(), null, null);
        }
        return this.unloadState = ((chunk != null || entityChunk != null || poiChunk != null) ? new UnloadState(this, chunk, entityChunk, poiChunk) : null);
    }
    
    void unloadStage2(final UnloadState state) {
        this.unloadState = null;
        final ChunkAccess chunk = state.chunk();
        final ChunkEntitySlices entityChunk = state.entityChunk();
        final PoiChunk poiChunk = state.poiChunk();
        final boolean shouldLevelChunkNotSave = PlatformHooks.get().forceNoSave(chunk);
        if (chunk != null) {
            if (chunk instanceof final LevelChunk levelChunk) {
                levelChunk.setLoaded(false);
                PlatformHooks.get().chunkUnloadFromWorld(levelChunk);
            }
            final Completable<CompoundTag>[] chunkWrite = (Completable<CompoundTag>[])new Completable[] { null };
            if (!shouldLevelChunkNotSave) {
                this.saveChunk(chunk, true, chunkWrite);
            }
            if (chunk instanceof final LevelChunk levelChunk2) {
                this.world.unload(levelChunk2);
            }
            this.asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, chunkWrite[0]);
        }
        if (entityChunk != null) {
            final Completable<CompoundTag>[] entityWrite = (Completable<CompoundTag>[])new Completable[] { null };
            this.saveEntities(entityChunk, true, entityWrite);
            if (entityChunk.unload()) {
                final ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
                try {
                    entityChunk.setTransient(true);
                    this.entityChunk = entityChunk;
                }
                finally {
                    this.scheduler.schedulingLockArea.unlock(schedulingLock);
                }
            }
            else {
                this.world.moonrise$getEntityLookup().entitySectionUnload(this.chunkX, this.chunkZ);
            }
            this.asyncCompleteUnloadTask(MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, entityWrite[0]);
        }
        if (poiChunk != null) {
            final Completable<CompoundTag>[] poiWrite = (Completable<CompoundTag>[])new Completable[] { null };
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
        return this.entityChunk == null && this.poiChunk == null && this.currentChunk == null && this.isSafeToUnload() == null;
    }
    
    private void cancelGenTask() {
        if (this.generationTask != null) {
            this.generationTask.cancel();
        }
        else if (!this.neighboursBlockingGenTask.isEmpty()) {
            for (final NewChunkHolder neighbour : this.neighboursBlockingGenTask) {
                if (neighbour.neighboursWaitingForUs.remove((Object)this) == null) {
                    throw new IllegalStateException("Corrupt state");
                }
                if (!neighbour.neighboursWaitingForUs.isEmpty()) {
                    continue;
                }
                neighbour.checkUnload();
            }
            this.neighboursBlockingGenTask.clear();
            this.checkUnload();
        }
    }
    
    public void processTicketLevelUpdate(final List<ChunkProgressionTask> scheduledTasks, final List<NewChunkHolder> changedLoadStatus) {
        final int oldLevel = this.oldTicketLevel;
        final int newLevel = this.currentTicketLevel;
        if (oldLevel == newLevel) {
            return;
        }
        this.oldTicketLevel = newLevel;
        final FullChunkStatus oldState = ChunkLevel.fullStatus(oldLevel);
        final FullChunkStatus newState = ChunkLevel.fullStatus(newLevel);
        final boolean oldUnloaded = oldLevel > ChunkHolderManager.MAX_TICKET_LEVEL;
        final boolean newUnloaded = newLevel > ChunkHolderManager.MAX_TICKET_LEVEL;
        final ChunkStatus maxGenerationStatusOld = ChunkLevel.generationStatus(oldLevel);
        final ChunkStatus maxGenerationStatusNew = ChunkLevel.generationStatus(newLevel);
        if (this.requestedGenStatus != null && !newState.isOrAfterFull && newLevel > oldLevel) {
            if (newUnloaded) {
                this.requestedGenStatus = null;
                this.cancelGenTask();
            }
            else {
                final ChunkStatus toCancel = maxGenerationStatusNew.moonrise$getNextStatus();
                final ChunkStatus currentRequestedStatus = this.requestedGenStatus;
                if (currentRequestedStatus.isOrAfter(toCancel)) {
                    if (this.currentGenStatus != null && this.currentGenStatus.isOrAfter(maxGenerationStatusNew)) {
                        this.requestedGenStatus = null;
                        this.cancelGenTask();
                    }
                    else {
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
                    }
                    else {
                        this.scheduler.schedule(this.chunkX, this.chunkZ, ChunkStatus.FULL, this, scheduledTasks);
                    }
                }
            }
            else {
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
    
    private static int getFullNeighbourIndex(final int relativeX, final int relativeZ) {
        return relativeX + relativeZ * 5 + 12;
    }
    
    public final boolean isNeighbourFullLoaded(final int relativeX, final int relativeZ) {
        return (this.fullNeighbourChunksLoadedBitset & 1L << getFullNeighbourIndex(relativeX, relativeZ)) != 0x0L;
    }
    
    public final boolean setNeighbourFullLoaded(final int relativeX, final int relativeZ) {
        final int index = getFullNeighbourIndex(relativeX, relativeZ);
        this.fullNeighbourChunksLoadedBitset |= 1L << index;
        return this.updatePendingStatus();
    }
    
    public final boolean setNeighbourFullUnloaded(final int relativeX, final int relativeZ) {
        final int index = getFullNeighbourIndex(relativeX, relativeZ);
        this.fullNeighbourChunksLoadedBitset &= ~(1L << index);
        return this.updatePendingStatus();
    }
    
    private static long getLoadedMask(final int radius) {
        long mask = 0L;
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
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
    
    private static FullChunkStatus getStatusForBitset(final long bitset) {
        if ((bitset & NewChunkHolder.CHUNK_LOADED_MASK_RAD2) == NewChunkHolder.CHUNK_LOADED_MASK_RAD2) {
            return FullChunkStatus.ENTITY_TICKING;
        }
        if ((bitset & NewChunkHolder.CHUNK_LOADED_MASK_RAD1) == NewChunkHolder.CHUNK_LOADED_MASK_RAD1) {
            return FullChunkStatus.BLOCK_TICKING;
        }
        if ((bitset & NewChunkHolder.CHUNK_LOADED_MASK_RAD0) == NewChunkHolder.CHUNK_LOADED_MASK_RAD0) {
            return FullChunkStatus.FULL;
        }
        return FullChunkStatus.INACCESSIBLE;
    }
    
    private boolean updatePendingStatus() {
        final FullChunkStatus byTicketLevel = ChunkLevel.fullStatus(this.oldTicketLevel);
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
    
    private void onFullChunkLoadChange(final boolean loaded, final List<NewChunkHolder> changedFullStatus) {
        final ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ, 2);
        try {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int dx = -2; dx <= 2; ++dx) {
                    final NewChunkHolder holder = ((dx | dz) == 0x0) ? this : this.scheduler.chunkHolderManager.getChunkHolder(dx + this.chunkX, dz + this.chunkZ);
                    if (loaded) {
                        if (holder.setNeighbourFullLoaded(-dx, -dz)) {
                            changedFullStatus.add(holder);
                        }
                    }
                    else if (holder != null && holder.setNeighbourFullUnloaded(-dx, -dz)) {
                        changedFullStatus.add(holder);
                    }
                }
            }
        }
        finally {
            this.scheduler.schedulingLockArea.unlock(schedulingLock);
        }
    }
    
    private void changeEntityChunkStatus(final FullChunkStatus toStatus) {
        this.world.moonrise$getEntityLookup().chunkStatusChange(this.chunkX, this.chunkZ, toStatus);
    }
    
    private void updateCurrentState(final LevelChunk levelChunk, final FullChunkStatus to) {
        this.currentFullChunkStatus = to;
        levelChunk.chunkFullStatus = to;
    }
    
    public boolean handleFullStatusChange(final List<NewChunkHolder> changedFullStatus) {
        TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot update full status thread off-main");
        boolean ret = false;
        if (this.processingFullStatus) {
            return ret;
        }
        this.processingFullStatus = true;
        try {
            FullChunkStatus pending;
            while (true) {
                pending = this.pendingFullChunkStatus;
                final FullChunkStatus current = this.currentFullChunkStatus;
                if (pending == current) {
                    break;
                }
                ret = true;
                final LevelChunk chunk = (LevelChunk)this.currentChunk;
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
                    if (current.isOrAfterEntityTicking || !pending.isOrAfterEntityTicking) {
                        continue;
                    }
                    this.updateCurrentState(chunk, FullChunkStatus.ENTITY_TICKING);
                    this.changeEntityChunkStatus(FullChunkStatus.ENTITY_TICKING);
                    PlatformHooks.get().onChunkEntityTicking(chunk, this.vanillaChunkHolder);
                    this.completeFullStatusConsumers(FullChunkStatus.ENTITY_TICKING, chunk);
                }
                else {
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
                    if (!current.isOrAfterFull || pending.isOrAfterFull) {
                        continue;
                    }
                    this.onFullChunkLoadChange(false, changedFullStatus);
                    this.changeEntityChunkStatus(FullChunkStatus.INACCESSIBLE);
                    PlatformHooks.get().onChunkNotBorder(chunk, this.vanillaChunkHolder);
                    PlatformHooks.get().onChunkPostNotBorder(chunk, this.vanillaChunkHolder);
                    this.updateCurrentState(chunk, FullChunkStatus.INACCESSIBLE);
                }
            }
            if (pending == FullChunkStatus.INACCESSIBLE) {
                final ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ);
                try {
                    this.checkUnload();
                }
                finally {
                    this.scheduler.schedulingLockArea.unlock(schedulingLock);
                }
            }
            return ret;
        }
        finally {
            this.processingFullStatus = false;
        }
    }
    
    boolean upgradeGenTarget(final ChunkStatus toStatus) {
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
    
    public void setGenerationTarget(final ChunkStatus toStatus) {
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
    
    void addStatusConsumer(final ChunkStatus status, final Consumer<ChunkAccess> consumer) {
        this.statusWaiters.computeIfAbsent(status, keyInMap -> new ArrayList(4)).add(consumer);
    }
    
    private void completeStatusConsumers(ChunkStatus status, final ChunkAccess chunk) {
        do {
            this.completeStatusConsumers0(status, chunk);
        } while (chunk == null && status != (status = status.moonrise$getNextStatus()));
    }
    
    private void completeStatusConsumers0(final ChunkStatus status, final ChunkAccess chunk) {
        final List<Consumer<ChunkAccess>> consumers = this.statusWaiters.remove(status);
        if (consumers == null) {
            return;
        }
        this.scheduler.scheduleChunkTask(this.chunkX, this.chunkZ, () -> {
            consumers.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Consumer<ChunkAccess> consumer = iterator.next();
                try {
                    consumer.accept(chunk);
                }
                catch (final Throwable thr) {
                    NewChunkHolder.LOGGER.error("Failed to process chunk status callback", thr);
                }
            }
        }, Priority.HIGHEST);
    }
    
    void addFullStatusConsumer(final FullChunkStatus status, final Consumer<LevelChunk> consumer) {
        this.fullStatusWaiters.computeIfAbsent(status, keyInMap -> new ArrayList(4)).add(consumer);
    }
    
    private void completeFullStatusConsumers(final FullChunkStatus status, final LevelChunk chunk) {
        final List<Consumer<LevelChunk>> consumers = this.fullStatusWaiters.remove(status);
        if (consumers == null) {
            return;
        }
        this.scheduler.scheduleChunkTask(this.chunkX, this.chunkZ, () -> {
            consumers.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Consumer<LevelChunk> consumer = iterator.next();
                try {
                    consumer.accept(chunk);
                }
                catch (final Throwable thr) {
                    NewChunkHolder.LOGGER.error("Failed to process chunk status callback", thr);
                }
            }
        }, Priority.HIGHEST);
    }
    
    private void onChunkGenComplete(final ChunkAccess newChunk, final ChunkStatus newStatus, final List<ChunkProgressionTask> scheduleList, final List<NewChunkHolder> changedLoadStatus) {
        if (!this.neighboursBlockingGenTask.isEmpty()) {
            throw new IllegalStateException("Cannot have neighbours blocking this gen task");
        }
        if (newChunk != null || this.requestedGenStatus == null || !this.requestedGenStatus.isOrAfter(newStatus)) {
            this.completeStatusConsumers(newStatus, newChunk);
        }
        this.generationTask = null;
        this.generationTaskStatus = null;
        if (newChunk != null) {
            this.currentChunk = newChunk;
            this.currentGenStatus = newStatus;
            final ChunkCompletion completion = new ChunkCompletion(newChunk, newStatus);
            NewChunkHolder.CHUNK_COMPLETION_ARRAY_HANDLE.setVolatile(this.chunkCompletions, newStatus.getIndex(), completion);
            this.lastChunkCompletion = completion;
            final ChunkStatus requestedGenStatus = this.requestedGenStatus;
            List<NewChunkHolder> needsScheduling = null;
            boolean recalculatePriority = false;
            final Iterator<Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus>> iterator = this.neighboursWaitingForUs.reference2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                final Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry = iterator.next();
                final NewChunkHolder neighbour = entry.getKey();
                final ChunkStatus requiredStatus = entry.getValue();
                if (!newStatus.isOrAfter(requiredStatus)) {
                    if (requestedGenStatus != null && requestedGenStatus.isOrAfter(requiredStatus)) {
                        continue;
                    }
                    if (!neighbour.neighboursBlockingGenTask.remove(this)) {
                        throw new IllegalStateException("Neighbour is not waiting for us?");
                    }
                    if (neighbour.neighboursBlockingGenTask.isEmpty()) {
                        neighbour.checkUnload();
                    }
                    iterator.remove();
                }
                else {
                    recalculatePriority = true;
                    if (!neighbour.neighboursBlockingGenTask.remove(this)) {
                        throw new IllegalStateException("Neighbour is not waiting for us?");
                    }
                    if (neighbour.neighboursBlockingGenTask.isEmpty()) {
                        if (neighbour.requestedGenStatus != null) {
                            if (needsScheduling == null) {
                                needsScheduling = new ArrayList<NewChunkHolder>();
                            }
                            needsScheduling.add(neighbour);
                        }
                        else {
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
            }
            else {
                if (requestedGenStatus != null) {
                    this.requestedGenStatus = null;
                }
                this.setPriority(null);
                this.checkUnload();
                this.scheduleNeighbours(needsScheduling, scheduleList);
            }
            return;
        }
        final ChunkStatus requestedGenStatus2 = this.requestedGenStatus;
        this.requestedGenStatus = null;
        if (requestedGenStatus2 != null) {
            if (!this.neighboursWaitingForUs.isEmpty()) {
                final Iterator<Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus>> iterator2 = this.neighboursWaitingForUs.reference2ObjectEntrySet().fastIterator();
                while (iterator2.hasNext()) {
                    final Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry2 = iterator2.next();
                    final NewChunkHolder chunkHolder = entry2.getKey();
                    final ChunkStatus toStatus = entry2.getValue();
                    if (!requestedGenStatus2.isOrAfter(toStatus)) {
                        if (!chunkHolder.neighboursBlockingGenTask.remove(this)) {
                            throw new IllegalStateException("Corrupt state");
                        }
                        if (chunkHolder.neighboursBlockingGenTask.isEmpty()) {
                            chunkHolder.checkUnload();
                        }
                        iterator2.remove();
                    }
                }
            }
            this.scheduler.schedule(this.chunkX, this.chunkZ, requestedGenStatus2, this, scheduleList);
            return;
        }
        if (!this.neighboursWaitingForUs.isEmpty()) {
            for (final NewChunkHolder chunkHolder2 : this.neighboursWaitingForUs.keySet()) {
                if (!chunkHolder2.neighboursBlockingGenTask.remove(this)) {
                    throw new IllegalStateException("Corrupt state");
                }
                if (!chunkHolder2.neighboursBlockingGenTask.isEmpty()) {
                    continue;
                }
                chunkHolder2.checkUnload();
            }
            this.neighboursWaitingForUs.clear();
        }
        this.setPriority(null);
        this.checkUnload();
    }
    
    private void scheduleNeighbours(final List<NewChunkHolder> needsScheduling, final List<ChunkProgressionTask> scheduleList) {
        if (needsScheduling != null) {
            for (int i = 0, len = needsScheduling.size(); i < len; ++i) {
                final NewChunkHolder neighbour = needsScheduling.get(i);
                this.scheduler.schedule(neighbour.chunkX, neighbour.chunkZ, neighbour.requestedGenStatus, neighbour, scheduleList);
            }
        }
    }
    
    public void setGenerationTask(final ChunkProgressionTask generationTask, final ChunkStatus taskStatus, final List<NewChunkHolder> neighbours) {
        if (this.generationTask != null || (this.currentGenStatus != null && this.currentGenStatus.isOrAfter(taskStatus))) {
            throw new IllegalStateException("Currently generating or provided task is trying to generate to a level we are already at!");
        }
        if (this.requestedGenStatus == null || !this.requestedGenStatus.isOrAfter(taskStatus)) {
            throw new IllegalStateException("Cannot schedule generation task when not requested");
        }
        this.generationTask = generationTask;
        this.generationTaskStatus = taskStatus;
        for (int i = 0, len = neighbours.size(); i < len; ++i) {
            neighbours.get(i).addNeighbourUsingChunk();
        }
        this.checkUnload();
        generationTask.onComplete((access, thr) -> {
            if (generationTask != this.generationTask) {
                throw new IllegalStateException("Cannot complete generation task '" + String.valueOf(generationTask) + "' because we are waiting on '" + String.valueOf(this.generationTask) + "' instead!");
            }
            else if (thr != null) {
                if (this.genTaskException != null) {
                    NewChunkHolder.LOGGER.warn("Ignoring exception for " + this.toString(), thr);
                }
                else {
                    this.genTaskException = thr;
                    this.failedGenStatus = taskStatus;
                    this.genTaskFailedThread = Thread.currentThread();
                    this.scheduler.unrecoverableChunkSystemFailure(this.chunkX, this.chunkZ, Map.of("Generation task", ChunkTaskScheduler.stringIfNull(generationTask), "Task to status", ChunkTaskScheduler.stringIfNull(taskStatus)), thr);
                }
            }
            else {
                List<ChunkProgressionTask> tasks = ChunkHolderManager.getCurrentTicketUpdateScheduling();
                boolean scheduleTasks;
                if (tasks == null) {
                    scheduleTasks = true;
                    tasks = new ArrayList<ChunkProgressionTask>();
                }
                else {
                    scheduleTasks = false;
                }
                final List<NewChunkHolder> changedLoadStatus = new ArrayList<NewChunkHolder>();
                final ReentrantAreaLock.Node schedulingLock = this.scheduler.schedulingLockArea.lock(this.chunkX, this.chunkZ, 2 * ChunkTaskScheduler.getMaxAccessRadius());
                try {
                    for (int j = 0, len2 = neighbours.size(); j < len2; ++j) {
                        neighbours.get(j).removeNeighbourUsingChunk();
                    }
                    this.onChunkGenComplete(access, taskStatus, tasks, changedLoadStatus);
                }
                finally {
                    this.scheduler.schedulingLockArea.unlock(schedulingLock);
                }
                this.scheduler.chunkHolderManager.addChangedStatuses(changedLoadStatus);
                if (scheduleTasks) {
                    for (int k = 0, len3 = tasks.size(); k < len3; ++k) {
                        tasks.get(k).schedule();
                    }
                }
            }
        });
    }
    
    public PoiChunk getPoiChunk() {
        return this.poiChunk;
    }
    
    public ChunkEntitySlices getEntityChunk() {
        return this.entityChunk;
    }
    
    public SaveStat save(final boolean shutdown) {
        TickThread.ensureTickThread(this.world, this.chunkX, this.chunkZ, "Cannot save data off-main");
        ChunkAccess chunk = this.getCurrentChunk();
        PoiChunk poi = this.getPoiChunk();
        ChunkEntitySlices entities = this.getEntityChunk();
        boolean executedUnloadTask = false;
        final boolean[] executedUnloadTasks = new boolean[NewChunkHolder.REGION_FILE_TYPES.length];
        if (shutdown) {
            if (this.unloadState != null) {
                chunk = this.unloadState.chunk();
                poi = this.unloadState.poiChunk();
                entities = this.unloadState.entityChunk();
            }
            for (final MoonriseRegionFileIO.RegionFileType regionFileType : NewChunkHolder.REGION_FILE_TYPES) {
                final UnloadTask unloadTask = this.getUnloadTask(regionFileType);
                if (unloadTask != null) {
                    final PrioritisedExecutor.PrioritisedTask task = unloadTask.task();
                    if (task != null && task.isQueued()) {
                        final boolean executed = task.execute();
                        executedUnloadTask |= executed;
                        executedUnloadTasks[regionFileType.ordinal()] = executed;
                    }
                }
            }
        }
        final boolean forceNoSaveChunk = PlatformHooks.get().forceNoSave(chunk);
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
        return (executedUnloadTask | canSaveChunk | canSaveEntities | canSavePOI) ? new SaveStat(canSaveChunk | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.CHUNK_DATA.ordinal()], canSaveEntities | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.ENTITY_DATA.ordinal()], canSavePOI | executedUnloadTasks[MoonriseRegionFileIO.RegionFileType.POI_DATA.ordinal()]) : null;
    }
    
    private boolean saveChunk(final ChunkAccess chunk, final boolean unloading, final Completable<CompoundTag>[] chunkSave) {
        if (UniverseConfig.disableWorldDataSaving || !chunk.isUnsaved()) {
            return false;
        }
        try {
            final SerializableChunkData chunkData = SerializableChunkData.copyOf(this.world, chunk);
            PlatformHooks.get().chunkSyncSave(this.world, chunk, chunkData);
            chunk.tryMarkSaved();
            final Completable<CompoundTag> completable = (Completable<CompoundTag>)new Completable();
            final Runnable run = () -> {
                CompoundTag data;
                try {
                    data = chunkData.write();
                }
                catch (final Throwable thr2) {
                    NewChunkHolder.LOGGER.error("Failed to save chunk data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world), thr2);
                    completable.completeExceptionally(thr2);
                    return;
                }
                completable.complete((Object)data);
                return;
            };
            PrioritisedExecutor.PrioritisedTask task;
            if (unloading) {
                this.chunkDataUnload.toRun().setRunnable(run);
                task = this.chunkDataUnload.task();
            }
            else {
                task = this.scheduler.saveExecutor.createTask(run);
            }
            task.queue();
            MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, completable, task, MoonriseRegionFileIO.RegionFileType.CHUNK_DATA, Priority.NORMAL);
            if (chunkSave != null) {
                chunkSave[0] = completable;
            }
        }
        catch (final Throwable thr) {
            NewChunkHolder.LOGGER.error("Failed to save chunk data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world), thr);
        }
        return true;
    }
    
    private boolean saveEntities(final ChunkEntitySlices entities, final boolean unloading, final Completable<CompoundTag>[] entitySave) {
        if (UniverseConfig.disableWorldDataSaving) {
            return false;
        }
        try {
            if (entities.isTransient()) {
                if (!unloading) {
                    return false;
                }
                final CompoundTag save = entities.save();
                if (save == null) {
                    return false;
                }
                final Completable<CompoundTag> mergeFrom = MoonriseRegionFileIO.loadDataAsync(this.world, this.chunkX, this.chunkZ, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, false, Priority.NORMAL);
                final Throwable thr;
                final Completable<CompoundTag> toWrite = (Completable<CompoundTag>)mergeFrom.handle((onDisk, thr) -> {
                    if (thr != null) {
                        NewChunkHolder.LOGGER.error("Cannot merge transient entities for chunk (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world) + "', data on disk will be replaced", thr);
                        return save;
                    }
                    else {
                        ChunkEntitySlices.copyEntities(onDisk, save);
                        return save;
                    }
                });
                MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, toWrite, null, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA, Priority.NORMAL);
                this.lastEntitySaveNull = false;
                if (entitySave != null) {
                    entitySave[0] = toWrite;
                }
                return true;
            }
            else {
                final CompoundTag save = entities.save();
                if (save == null && this.lastEntitySaveNull) {
                    return false;
                }
                MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, save, MoonriseRegionFileIO.RegionFileType.ENTITY_DATA);
                this.lastEntitySaveNull = (save == null);
                if (entitySave != null) {
                    entitySave[0] = (Completable<CompoundTag>)Completable.completed((Object)save);
                }
            }
        }
        catch (final Throwable thr) {
            NewChunkHolder.LOGGER.error("Failed to save entity data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world), thr);
        }
        return true;
    }
    
    private boolean savePOI(final PoiChunk poi, final boolean unloading, final Completable<CompoundTag>[] poiSave) {
        if (UniverseConfig.disableWorldDataSaving) {
            return false;
        }
        try {
            final CompoundTag save = poi.save();
            poi.setDirty(false);
            if (save == null && this.lastPoiSaveNull) {
                return false;
            }
            MoonriseRegionFileIO.scheduleSave(this.world, this.chunkX, this.chunkZ, save, MoonriseRegionFileIO.RegionFileType.POI_DATA);
            this.lastPoiSaveNull = (save == null);
            if (poiSave != null) {
                poiSave[0] = (Completable<CompoundTag>)Completable.completed((Object)save);
            }
        }
        catch (final Throwable thr) {
            NewChunkHolder.LOGGER.error("Failed to save poi data (" + this.chunkX + "," + this.chunkZ + ") in world '" + WorldUtil.getWorldName(this.world), thr);
        }
        return true;
    }
    
    @Override
    public String toString() {
        final ChunkCompletion lastCompletion = this.lastChunkCompletion;
        final ChunkEntitySlices entityChunk = this.entityChunk;
        final FullChunkStatus pendingFullStatus = this.pendingFullChunkStatus;
        final FullChunkStatus currentFullStatus = this.currentFullChunkStatus;
        return "NewChunkHolder{world=" + WorldUtil.getWorldName(this.world) + ", chunkX=" + this.chunkX + ", chunkZ=" + this.chunkZ + ", entityChunkFromDisk=" + (entityChunk != null && !entityChunk.isTransient()) + ", lastChunkCompletion={chunk_class=" + ((lastCompletion == null || lastCompletion.chunk() == null) ? "null" : lastCompletion.chunk().getClass().getName()) + ",status=" + String.valueOf((lastCompletion == null) ? "null" : lastCompletion.genStatus()) + "}, currentGenStatus=" + String.valueOf(this.currentGenStatus) + ", requestedGenStatus=" + String.valueOf(this.requestedGenStatus) + ", generationTask=" + String.valueOf(this.generationTask) + ", generationTaskStatus=" + String.valueOf(this.generationTaskStatus) + ", priority=" + String.valueOf(this.priority) + ", priorityLocked=" + this.priorityLocked + ", neighbourRequestedPriority=" + String.valueOf(this.neighbourRequestedPriority) + ", effective_priority=" + String.valueOf(this.getEffectivePriority(null)) + ", oldTicketLevel=" + this.oldTicketLevel + ", currentTicketLevel=" + this.currentTicketLevel + ", totalNeighboursUsingThisChunk=" + this.totalNeighboursUsingThisChunk + ", fullNeighbourChunksLoadedBitset=" + this.fullNeighbourChunksLoadedBitset + ", currentChunkStatus=" + String.valueOf(currentFullStatus) + ", pendingChunkStatus=" + String.valueOf(pendingFullStatus) + ", is_unload_safe=" + this.isSafeToUnload() + ", killed=" + this.unloaded;
    }
    
    private static JsonElement serializeStacktraceElement(final StackTraceElement element) {
        return (element == null) ? JsonNull.INSTANCE : new JsonPrimitive(element.toString());
    }
    
    private static JsonObject serializeCompletable(final CallbackCompletable<?> completable) {
        final JsonObject ret = new JsonObject();
        if (completable == null) {
            return ret;
        }
        ret.addProperty("valid", Boolean.TRUE);
        final boolean isCompleted = completable.isCompleted();
        ret.addProperty("completed", isCompleted);
        if (isCompleted) {
            final Throwable throwable = completable.getThrowable();
            if (throwable != null) {
                final JsonArray throwableJson = new JsonArray();
                ret.add("throwable", throwableJson);
                for (final StackTraceElement element : throwable.getStackTrace()) {
                    throwableJson.add(serializeStacktraceElement(element));
                }
            }
            else {
                final Object result = completable.getResult();
                ret.add("result_class", (result == null) ? JsonNull.INSTANCE : new JsonPrimitive(result.getClass().getName()));
            }
        }
        return ret;
    }
    
    public JsonObject getDebugJson() {
        final JsonObject ret = new JsonObject();
        final ChunkCompletion lastCompletion = this.lastChunkCompletion;
        final ChunkEntitySlices slices = this.entityChunk;
        final PoiChunk poiChunk = this.poiChunk;
        ret.addProperty("chunkX", this.chunkX);
        ret.addProperty("chunkZ", this.chunkZ);
        ret.addProperty("entity_chunk", (slices == null) ? "null" : ("transient=" + slices.isTransient()));
        ret.addProperty("poi_chunk", "null=" + (poiChunk == null));
        ret.addProperty("completed_chunk_class", (lastCompletion == null) ? "null" : lastCompletion.chunk().getClass().getName());
        ret.addProperty("completed_gen_status", (lastCompletion == null) ? "null" : lastCompletion.genStatus().toString());
        ret.addProperty("priority", Objects.toString(this.priority));
        ret.addProperty("neighbour_requested_priority", Objects.toString(this.neighbourRequestedPriority));
        ret.addProperty("generation_task", Objects.toString(this.generationTask));
        ret.addProperty("is_safe_unload", Objects.toString(this.isSafeToUnload()));
        ret.addProperty("old_ticket_level", this.oldTicketLevel);
        ret.addProperty("current_ticket_level", this.currentTicketLevel);
        ret.addProperty("neighbours_using_chunk", this.totalNeighboursUsingThisChunk);
        final JsonObject neighbourWaitState = new JsonObject();
        ret.add("neighbour_state", neighbourWaitState);
        final JsonArray blockingGenNeighbours = new JsonArray();
        neighbourWaitState.add("blocking_gen_task", blockingGenNeighbours);
        for (final NewChunkHolder blockingGenNeighbour : this.neighboursBlockingGenTask) {
            final JsonObject neighbour = new JsonObject();
            blockingGenNeighbours.add(neighbour);
            neighbour.addProperty("chunkX", blockingGenNeighbour.chunkX);
            neighbour.addProperty("chunkZ", blockingGenNeighbour.chunkZ);
        }
        final JsonArray neighboursWaitingForUs = new JsonArray();
        neighbourWaitState.add("neighbours_waiting_on_us", neighboursWaitingForUs);
        for (final Reference2ObjectMap.Entry<NewChunkHolder, ChunkStatus> entry : this.neighboursWaitingForUs.reference2ObjectEntrySet()) {
            final NewChunkHolder holder = entry.getKey();
            final ChunkStatus status = entry.getValue();
            final JsonObject neighbour2 = new JsonObject();
            neighboursWaitingForUs.add(neighbour2);
            neighbour2.addProperty("chunkX", holder.chunkX);
            neighbour2.addProperty("chunkZ", holder.chunkZ);
            neighbour2.addProperty("waiting_for", Objects.toString(status));
        }
        ret.addProperty("pending_chunk_full_status", Objects.toString(this.pendingFullChunkStatus));
        ret.addProperty("current_chunk_full_status", Objects.toString(this.currentFullChunkStatus));
        ret.addProperty("generation_task", Objects.toString(this.generationTask));
        ret.addProperty("requested_generation", Objects.toString(this.requestedGenStatus));
        ret.addProperty("has_entity_load_task", this.entityDataLoadTask != null);
        ret.addProperty("has_poi_load_task", this.poiDataLoadTask != null);
        final UnloadTask entityDataUnload = this.entityDataUnload;
        final UnloadTask poiDataUnload = this.poiDataUnload;
        final UnloadTask chunkDataUnload = this.chunkDataUnload;
        ret.add("entity_unload_completable", serializeCompletable((entityDataUnload == null) ? null : entityDataUnload.completable()));
        ret.add("poi_unload_completable", serializeCompletable((poiDataUnload == null) ? null : poiDataUnload.completable()));
        ret.add("chunk_unload_completable", serializeCompletable((chunkDataUnload == null) ? null : chunkDataUnload.completable()));
        final PrioritisedExecutor.PrioritisedTask unloadTask = (chunkDataUnload == null) ? null : chunkDataUnload.task();
        if (unloadTask == null) {
            ret.addProperty("unload_task_priority", "null");
            ret.addProperty("unload_task_suborder", 0L);
        }
        else {
            ret.addProperty("unload_task_priority", Objects.toString(unloadTask.getPriority()));
            ret.addProperty("unload_task_suborder", unloadTask.getSubOrder());
        }
        ret.addProperty("killed", this.unloaded);
        return ret;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(NewChunkHolder.class);
        EMPTY_ENTITY_CHUNK = new CompoundTag();
        ALL_STATUSES = ChunkStatus.getStatusList().toArray(new ChunkStatus[0]);
        CHUNK_COMPLETION_ARRAY_HANDLE = ConcurrentUtil.getArrayHandle(ChunkCompletion[].class);
        CHUNK_LOADED_MASK_RAD0 = getLoadedMask(0);
        CHUNK_LOADED_MASK_RAD1 = getLoadedMask(1);
        CHUNK_LOADED_MASK_RAD2 = getLoadedMask(2);
        REGION_FILE_TYPES = MoonriseRegionFileIO.RegionFileType.values();
    }
    
    private static final class EntityDataLoadTaskCallback extends GenericDataLoadTaskCallback
    {
        public EntityDataLoadTaskCallback(final Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, final NewChunkHolder chunkHolder) {
            super(consumer, chunkHolder);
        }
        
        @Override
        void internalCancel() {
            super.chunkHolder.entityDataLoadTaskWaiters.remove(this);
            super.chunkHolder.entityDataLoadTask.cancel();
        }
    }
    
    private static final class PoiDataLoadTaskCallback extends GenericDataLoadTaskCallback
    {
        public PoiDataLoadTaskCallback(final Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, final NewChunkHolder chunkHolder) {
            super(consumer, chunkHolder);
        }
        
        @Override
        void internalCancel() {
            super.chunkHolder.poiDataLoadTaskWaiters.remove(this);
            super.chunkHolder.poiDataLoadTask.cancel();
        }
    }
    
    public abstract static class GenericDataLoadTaskCallback implements Cancellable
    {
        protected final Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer;
        protected final NewChunkHolder chunkHolder;
        protected boolean completed;
        protected GenericDataLoadTask<?, ?> schedule;
        protected final AtomicBoolean scheduled;
        
        public GenericDataLoadTaskCallback(final Consumer<GenericDataLoadTask.TaskResult<?, Throwable>> consumer, final NewChunkHolder chunkHolder) {
            this.scheduled = new AtomicBoolean();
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
            return !this.completed && (this.completed = true);
        }
        
        void markCompleted() {
            if (this.completed) {
                throw new IllegalStateException("May not be completed here");
            }
            this.completed = true;
        }
        
        void acceptCompleted(final GenericDataLoadTask.TaskResult<?, Throwable> result) {
            if (result == null) {
                throw new NullPointerException("Result cannot be null (cancelled)");
            }
            if (this.completed) {
                this.consumer.accept(result);
                return;
            }
            throw new IllegalStateException("Cannot be uncompleted at this point");
        }
        
        abstract void internalCancel();
        
        @Override
        public boolean cancel() {
            final NewChunkHolder holder = this.chunkHolder;
            final ReentrantAreaLock.Node schedulingLock = holder.scheduler.schedulingLockArea.lock(holder.chunkX, holder.chunkZ);
            try {
                if (!this.completed) {
                    this.completed = true;
                    this.internalCancel();
                    return true;
                }
                return false;
            }
            finally {
                holder.scheduler.schedulingLockArea.unlock(schedulingLock);
            }
        }
    }
    
    record ChunkCompletion(ChunkAccess chunk, ChunkStatus genStatus) {}
    
    record UnloadState(NewChunkHolder holder, ChunkAccess chunk, ChunkEntitySlices entityChunk, PoiChunk poiChunk) {}
    
    record UnloadTask(CallbackCompletable<CompoundTag> completable, PrioritisedExecutor.PrioritisedTask task, LazyRunnable toRun) {}
    
    record SaveStat(boolean savedChunk, boolean savedEntityChunk, boolean savedPoiChunk) {}
}
