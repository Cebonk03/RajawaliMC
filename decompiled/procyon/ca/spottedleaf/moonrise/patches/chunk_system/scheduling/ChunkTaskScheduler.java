// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import java.util.Arrays;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.moonrise.common.util.JsonUtil;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import com.google.gson.JsonArray;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.server.level.ServerPlayer;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import net.minecraft.server.level.ChunkMap;
import ca.spottedleaf.moonrise.patches.chunk_system.util.ParallelSearchRadiusIteration;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkUpgradeGenericStatusTask;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkFullTask;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkLightTask;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkLoadTask;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import java.util.List;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import java.util.ArrayList;
import net.minecraft.world.level.chunk.ChunkAccess;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.function.Consumer;
import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.Iterator;
import net.minecraft.CrashReportCategory;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.Objects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import java.util.Map;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.moonrise.common.util.MoonriseCommon;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import ca.spottedleaf.moonrise.patches.chunk_system.status.ChunkSystemChunkStep;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.concurrentutil.executor.queue.PrioritisedTaskQueue;
import ca.spottedleaf.concurrentutil.executor.thread.BalancedPrioritisedThreadPool;
import ca.spottedleaf.concurrentutil.executor.queue.AreaDependentQueue;
import net.minecraft.server.level.ServerLevel;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.level.TicketType;
import org.slf4j.Logger;

public final class ChunkTaskScheduler
{
    private static final Logger LOGGER;
    public static final TicketType CHUNK_LOAD;
    private static final AtomicLong CHUNK_LOAD_IDS;
    public static final TicketType NON_FULL_CHUNK_LOAD;
    private static final AtomicLong NON_FULL_CHUNK_LOAD_IDS;
    public static final TicketType ENTITY_LOAD;
    private static final AtomicLong ENTITY_LOAD_IDS;
    public static final TicketType POI_LOAD;
    private static final AtomicLong POI_LOAD_IDS;
    public static final TicketType CHUNK_RELIGHT;
    private static final AtomicLong CHUNK_RELIGHT_IDS;
    public final ServerLevel world;
    public final AreaDependentQueue radiusAwareScheduler;
    public final BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue parallelGenExecutor;
    public final BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue loadExecutor;
    public final BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue ioExecutor;
    public final BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue compressionExecutor;
    public final BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue saveExecutor;
    private final PrioritisedTaskQueue mainThreadExecutor;
    public final ChunkHolderManager chunkHolderManager;
    private static final int[] ACCESS_RADIUS_TABLE_LOAD;
    private static final int[] ACCESS_RADIUS_TABLE_GEN;
    private static final int[] ACCESS_RADIUS_TABLE;
    private static final int MAX_ACCESS_RADIUS;
    public final ReentrantAreaLock schedulingLockArea;
    private final int lockShift;
    private volatile boolean shutdown;
    private final AtomicBoolean failedChunkSystem;
    public static final ArrayDeque<ChunkInfo> WAITING_CHUNKS;
    
    public static Long getNextChunkLoadId() {
        return ChunkTaskScheduler.CHUNK_LOAD_IDS.getAndIncrement();
    }
    
    public static Long getNextNonFullLoadId() {
        return ChunkTaskScheduler.NON_FULL_CHUNK_LOAD_IDS.getAndIncrement();
    }
    
    public static Long getNextEntityLoadId() {
        return ChunkTaskScheduler.ENTITY_LOAD_IDS.getAndIncrement();
    }
    
    public static Long getNextPoiLoadId() {
        return ChunkTaskScheduler.POI_LOAD_IDS.getAndIncrement();
    }
    
    public static Long getNextChunkRelightId() {
        return ChunkTaskScheduler.CHUNK_RELIGHT_IDS.getAndIncrement();
    }
    
    public static int getTicketLevel(final ChunkStatus status) {
        return ChunkLevel.byStatus(status);
    }
    
    private static int getAccessRadius0(final ChunkStatus toStatus, final ChunkPyramid pyramid) {
        if (toStatus == ChunkStatus.EMPTY) {
            return 0;
        }
        final ChunkStep chunkStep = pyramid.getStepTo(toStatus);
        int maxRange;
        for (int radius = maxRange = chunkStep.getAccumulatedRadiusOf(ChunkStatus.EMPTY), dist = 0; dist <= radius; ++dist) {
            final ChunkStatus requiredNeighbourStatus = chunkStep.moonrise$getRequiredStatusAtRadius(dist);
            final int rad = ChunkTaskScheduler.ACCESS_RADIUS_TABLE[requiredNeighbourStatus.getIndex()];
            if (rad == -1) {
                throw new IllegalStateException();
            }
            maxRange = Math.max(maxRange, dist + rad);
        }
        return maxRange;
    }
    
    public static int getMaxAccessRadius() {
        return ChunkTaskScheduler.MAX_ACCESS_RADIUS;
    }
    
    public static int getAccessRadius(final ChunkStatus genStatus) {
        return ChunkTaskScheduler.ACCESS_RADIUS_TABLE[genStatus.getIndex()];
    }
    
    public static int getAccessRadius(final FullChunkStatus status) {
        return status.ordinal() - 1 + getAccessRadius(ChunkStatus.FULL);
    }
    
    public final int getChunkSystemLockShift() {
        return this.lockShift;
    }
    
    public boolean hasShutdown() {
        return this.shutdown;
    }
    
    public void setShutdown(final boolean shutdown) {
        this.shutdown = shutdown;
    }
    
    public ChunkTaskScheduler(final ServerLevel world) {
        this.mainThreadExecutor = new PrioritisedTaskQueue();
        this.failedChunkSystem = new AtomicBoolean();
        this.world = world;
        this.lockShift = Math.max(world.moonrise$getRegionChunkShift(), 6);
        this.schedulingLockArea = new ReentrantAreaLock(this.getChunkSystemLockShift());
        this.parallelGenExecutor = MoonriseCommon.SERVER_GROUP.createExecutor();
        this.loadExecutor = MoonriseCommon.SERVER_GROUP.createExecutor();
        this.radiusAwareScheduler = new AreaDependentQueue(this.parallelGenExecutor, 4);
        this.ioExecutor = MoonriseCommon.SERVER_IO_GROUP.createExecutor();
        this.compressionExecutor = MoonriseCommon.SERVER_GROUP.createExecutor();
        this.saveExecutor = MoonriseCommon.SERVER_GROUP.createExecutor();
        this.chunkHolderManager = new ChunkHolderManager(world, this);
    }
    
    public static Object stringIfNull(final Object obj) {
        return (obj == null) ? "null" : obj;
    }
    
    public void unrecoverableChunkSystemFailure(final int chunkX, final int chunkZ, final Map<String, Object> objectsOfInterest, final Throwable thr) {
        final NewChunkHolder holder = this.chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        ChunkTaskScheduler.LOGGER.error("Chunk system error at chunk (" + chunkX + "," + chunkZ + "), holder: " + String.valueOf(holder) + ", exception:", new Throwable(thr));
        if (this.failedChunkSystem.getAndSet(true)) {
            return;
        }
        final ReportedException reportedException = (ReportedException)((thr instanceof ReportedException) ? thr : new ReportedException(new CrashReport("Chunk system error", thr)));
        CrashReportCategory crashReportCategory = reportedException.getReport().addCategory("Chunk system details");
        crashReportCategory.setDetail("Chunk coordinate", new ChunkPos(chunkX, chunkZ).toString());
        crashReportCategory.setDetail("ChunkHolder", Objects.toString(holder));
        crashReportCategory.setDetail("unrecoverableChunkSystemFailure caller thread", Thread.currentThread().getName());
        crashReportCategory = reportedException.getReport().addCategory("Chunk System Objects of Interest");
        for (final Map.Entry<String, Object> entry : objectsOfInterest.entrySet()) {
            final Throwable value = entry.getValue();
            if (value instanceof Throwable) {
                final Throwable thrObject = value;
                crashReportCategory.setDetailError(Objects.toString(entry.getKey()), thrObject);
            }
            else {
                crashReportCategory.setDetail(Objects.toString(entry.getKey()), Objects.toString(entry.getValue()));
            }
        }
        final Runnable crash = () -> {
            throw new RuntimeException("Chunk system crash propagated from unrecoverableChunkSystemFailure", reportedException);
        };
        this.scheduleChunkTask(chunkX, chunkZ, crash, Priority.BLOCKING);
        this.world.getServer().moonrise$setChunkSystemCrash(new RuntimeException("Chunk system crash propagated from unrecoverableChunkSystemFailure", reportedException));
    }
    
    public boolean executeMainThreadTask() {
        TickThread.ensureTickThread("Cannot execute main thread task off-main");
        return this.mainThreadExecutor.executeTask();
    }
    
    public void executeAllRecentlyQueuedMainThreadTasks() {
        final long executed = this.mainThreadExecutor.getTotalTasksExecuted();
        final long scheduled = this.mainThreadExecutor.getTotalTasksScheduled();
        for (long left = scheduled - executed, i = 0L; i < left && this.mainThreadExecutor.executeTask(); ++i) {}
    }
    
    public void raisePriority(final int x, final int z, final Priority priority) {
        this.chunkHolderManager.raisePriority(x, z, priority);
    }
    
    public void setPriority(final int x, final int z, final Priority priority) {
        this.chunkHolderManager.setPriority(x, z, priority);
    }
    
    public void lowerPriority(final int x, final int z, final Priority priority) {
        this.chunkHolderManager.lowerPriority(x, z, priority);
    }
    
    public void scheduleTickingState(final int chunkX, final int chunkZ, final FullChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<LevelChunk> onComplete) {
        final int radius = toStatus.ordinal() - 1;
        if (!TickThread.isTickThreadFor(this.world, chunkX, chunkZ, Math.max(0, radius))) {
            this.scheduleChunkTask(chunkX, chunkZ, () -> this.scheduleTickingState(chunkX, chunkZ, toStatus, addTicket, priority, onComplete), priority);
            return;
        }
        final int accessRadius = getAccessRadius(toStatus);
        if (this.chunkHolderManager.ticketLockArea.isHeldByCurrentThread(chunkX, chunkZ, accessRadius)) {
            throw new IllegalStateException("Cannot schedule chunk load during ticket level update");
        }
        if (this.schedulingLockArea.isHeldByCurrentThread(chunkX, chunkZ, accessRadius)) {
            throw new IllegalStateException("Cannot schedule chunk loading recursively");
        }
        if (toStatus == FullChunkStatus.INACCESSIBLE) {
            throw new IllegalArgumentException("Cannot wait for INACCESSIBLE status");
        }
        final int minLevel = 33 - (toStatus.ordinal() - 1);
        final Long chunkReference = addTicket ? getNextChunkLoadId() : null;
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        if (addTicket) {
            this.chunkHolderManager.addTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunkKey, minLevel, chunkReference);
            this.chunkHolderManager.processTicketUpdates();
        }
        LevelChunk chunk;
        final Consumer<LevelChunk> loadCallback = (onComplete == null && !addTicket) ? null : (chunk -> {
            try {
                if (onComplete != null) {
                    onComplete.accept(chunk);
                }
            }
            finally {
                if (addTicket) {
                    this.chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunkKey, minLevel, chunkReference);
                }
            }
            return;
        });
        final ReentrantAreaLock.Node ticketLock = this.chunkHolderManager.ticketLockArea.lock(chunkX, chunkZ, accessRadius);
        boolean scheduled;
        try {
            final ReentrantAreaLock.Node schedulingLock = this.schedulingLockArea.lock(chunkX, chunkZ, accessRadius);
            try {
                final NewChunkHolder chunkHolder = this.chunkHolderManager.getChunkHolder(chunkKey);
                if (chunkHolder == null || chunkHolder.getTicketLevel() > minLevel) {
                    scheduled = false;
                    chunk = null;
                }
                else {
                    final FullChunkStatus currStatus = chunkHolder.getChunkStatus();
                    if (currStatus.isOrAfter(toStatus)) {
                        scheduled = false;
                        chunk = (LevelChunk)chunkHolder.getCurrentChunk();
                    }
                    else {
                        scheduled = true;
                        chunk = null;
                        for (int dz = -radius; dz <= radius; ++dz) {
                            for (int dx = -radius; dx <= radius; ++dx) {
                                final NewChunkHolder neighbour = ((dx | dz) == 0x0) ? chunkHolder : this.chunkHolderManager.getChunkHolder(dx + chunkX, dz + chunkZ);
                                if (neighbour != null) {
                                    neighbour.raisePriority(priority);
                                }
                            }
                        }
                        if (loadCallback != null) {
                            chunkHolder.addFullStatusConsumer(toStatus, loadCallback);
                        }
                    }
                }
            }
            finally {
                this.schedulingLockArea.unlock(schedulingLock);
            }
        }
        finally {
            this.chunkHolderManager.ticketLockArea.unlock(ticketLock);
        }
        if (loadCallback != null && !scheduled) {
            try {
                loadCallback.accept(chunk);
            }
            catch (final Throwable thr) {
                ChunkTaskScheduler.LOGGER.error("Failed to process chunk full status callback", thr);
            }
        }
    }
    
    public void scheduleChunkLoad(final int chunkX, final int chunkZ, final boolean gen, final ChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<ChunkAccess> onComplete) {
        if (gen) {
            this.scheduleChunkLoad(chunkX, chunkZ, toStatus, addTicket, priority, onComplete);
            return;
        }
        this.scheduleChunkLoad(chunkX, chunkZ, ChunkStatus.EMPTY, addTicket, priority, chunk -> {
            if (chunk == null) {
                if (onComplete != null) {
                    onComplete.accept(null);
                }
            }
            else if (chunk.getPersistedStatus().isOrAfter(toStatus)) {
                this.scheduleChunkLoad(chunkX, chunkZ, toStatus, addTicket, priority, onComplete);
            }
            else if (onComplete != null) {
                onComplete.accept(null);
            }
        });
    }
    
    public boolean beginChunkLoadForNonFullSync(final int chunkX, final int chunkZ, final ChunkStatus toStatus, final Priority priority) {
        final int accessRadius = getAccessRadius(toStatus);
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final int minLevel = getTicketLevel(toStatus);
        final List<ChunkProgressionTask> tasks = new ArrayList<ChunkProgressionTask>();
        final ReentrantAreaLock.Node ticketLock = this.chunkHolderManager.ticketLockArea.lock(chunkX, chunkZ, accessRadius);
        try {
            final ReentrantAreaLock.Node schedulingLock = this.schedulingLockArea.lock(chunkX, chunkZ, accessRadius);
            try {
                final NewChunkHolder chunkHolder = this.chunkHolderManager.getChunkHolder(chunkKey);
                if (chunkHolder == null || chunkHolder.getTicketLevel() > minLevel) {
                    return false;
                }
                final ChunkStatus genStatus = chunkHolder.getCurrentGenStatus();
                if (genStatus != null && genStatus.isOrAfter(toStatus)) {
                    return true;
                }
                chunkHolder.raisePriority(priority);
                if (!chunkHolder.upgradeGenTarget(toStatus)) {
                    this.schedule(chunkX, chunkZ, toStatus, chunkHolder, tasks);
                }
            }
            finally {
                this.schedulingLockArea.unlock(schedulingLock);
            }
        }
        finally {
            this.chunkHolderManager.ticketLockArea.unlock(ticketLock);
        }
        for (int i = 0, len = tasks.size(); i < len; ++i) {
            tasks.get(i).schedule();
        }
        return true;
    }
    
    public ChunkAccess syncLoadNonFull(final int chunkX, final int chunkZ, final ChunkStatus status) {
        if (status == null || status.isOrAfter(ChunkStatus.FULL)) {
            throw new IllegalArgumentException("Status: " + String.valueOf(status));
        }
        if (!TickThread.isTickThread()) {
            return this.world.getChunkSource().getChunk(chunkX, chunkZ, status, true);
        }
        ChunkAccess loaded = this.world.moonrise$getSpecificChunkIfLoaded(chunkX, chunkZ, status);
        if (loaded != null) {
            return loaded;
        }
        if (this.hasShutdown()) {
            throw new IllegalStateException("Chunk system has shut down, cannot process chunk requests in world '" + WorldUtil.getWorldName(this.world) + "' at (" + chunkX + "," + chunkZ + ") status: " + String.valueOf(status));
        }
        final Long ticketId = getNextNonFullLoadId();
        final int ticketLevel = getTicketLevel(status);
        this.chunkHolderManager.addTicketAtLevel(ChunkTaskScheduler.NON_FULL_CHUNK_LOAD, chunkX, chunkZ, ticketLevel, ticketId);
        this.chunkHolderManager.processTicketUpdates();
        this.beginChunkLoadForNonFullSync(chunkX, chunkZ, status, Priority.BLOCKING);
        this.world.getChunkSource().mainThreadProcessor.managedBlock(() -> this.world.moonrise$getSpecificChunkIfLoaded(chunkX, chunkZ, status) != null);
        loaded = this.world.moonrise$getSpecificChunkIfLoaded(chunkX, chunkZ, status);
        this.chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.NON_FULL_CHUNK_LOAD, chunkX, chunkZ, ticketLevel, ticketId);
        if (loaded == null) {
            throw new IllegalStateException("Expected chunk to be loaded for status " + String.valueOf(status));
        }
        return loaded;
    }
    
    public void scheduleChunkLoad(final int chunkX, final int chunkZ, final ChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<ChunkAccess> onComplete) {
        if (!TickThread.isTickThreadFor(this.world, chunkX, chunkZ)) {
            this.scheduleChunkTask(chunkX, chunkZ, () -> this.scheduleChunkLoad(chunkX, chunkZ, toStatus, addTicket, priority, onComplete), priority);
            return;
        }
        final int accessRadius = getAccessRadius(toStatus);
        if (this.chunkHolderManager.ticketLockArea.isHeldByCurrentThread(chunkX, chunkZ, accessRadius)) {
            throw new IllegalStateException("Cannot schedule chunk load during ticket level update");
        }
        if (this.schedulingLockArea.isHeldByCurrentThread(chunkX, chunkZ, accessRadius)) {
            throw new IllegalStateException("Cannot schedule chunk loading recursively");
        }
        if (toStatus == ChunkStatus.FULL) {
            this.scheduleTickingState(chunkX, chunkZ, FullChunkStatus.FULL, addTicket, priority, (Consumer<LevelChunk>)onComplete);
            return;
        }
        final int minLevel = getTicketLevel(toStatus);
        final Long chunkReference = addTicket ? getNextChunkLoadId() : null;
        final long chunkKey = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        if (addTicket) {
            this.chunkHolderManager.addTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunkKey, minLevel, chunkReference);
            this.chunkHolderManager.processTicketUpdates();
        }
        ChunkAccess chunk;
        final Consumer<ChunkAccess> loadCallback = (onComplete == null && !addTicket) ? null : (chunk -> {
            try {
                if (onComplete != null) {
                    onComplete.accept(chunk);
                }
            }
            finally {
                if (addTicket) {
                    this.chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.CHUNK_LOAD, chunkKey, minLevel, chunkReference);
                }
            }
            return;
        });
        final List<ChunkProgressionTask> tasks = new ArrayList<ChunkProgressionTask>();
        final ReentrantAreaLock.Node ticketLock = this.chunkHolderManager.ticketLockArea.lock(chunkX, chunkZ, accessRadius);
        boolean scheduled;
        try {
            final ReentrantAreaLock.Node schedulingLock = this.schedulingLockArea.lock(chunkX, chunkZ, accessRadius);
            try {
                final NewChunkHolder chunkHolder = this.chunkHolderManager.getChunkHolder(chunkKey);
                if (chunkHolder == null || chunkHolder.getTicketLevel() > minLevel) {
                    scheduled = false;
                    chunk = null;
                }
                else {
                    final ChunkStatus genStatus = chunkHolder.getCurrentGenStatus();
                    if (genStatus != null && genStatus.isOrAfter(toStatus)) {
                        scheduled = false;
                        chunk = chunkHolder.getCurrentChunk();
                    }
                    else {
                        scheduled = true;
                        chunk = null;
                        chunkHolder.raisePriority(priority);
                        if (!chunkHolder.upgradeGenTarget(toStatus)) {
                            this.schedule(chunkX, chunkZ, toStatus, chunkHolder, tasks);
                        }
                        if (loadCallback != null) {
                            chunkHolder.addStatusConsumer(toStatus, loadCallback);
                        }
                    }
                }
            }
            finally {
                this.schedulingLockArea.unlock(schedulingLock);
            }
        }
        finally {
            this.chunkHolderManager.ticketLockArea.unlock(ticketLock);
        }
        for (int i = 0, len = tasks.size(); i < len; ++i) {
            tasks.get(i).schedule();
        }
        if (loadCallback != null && !scheduled) {
            try {
                loadCallback.accept(chunk);
            }
            catch (final Throwable thr) {
                ChunkTaskScheduler.LOGGER.error("Failed to process chunk status callback", thr);
            }
        }
    }
    
    private ChunkProgressionTask createTask(final int chunkX, final int chunkZ, final ChunkAccess chunk, final NewChunkHolder chunkHolder, final StaticCache2D<GenerationChunkHolder> neighbours, final ChunkStatus toStatus, final Priority initialPriority) {
        if (toStatus == ChunkStatus.EMPTY) {
            return new ChunkLoadTask(this, this.world, chunkX, chunkZ, chunkHolder, initialPriority);
        }
        if (toStatus == ChunkStatus.LIGHT) {
            return new ChunkLightTask(this, this.world, chunkX, chunkZ, chunk, initialPriority);
        }
        if (toStatus == ChunkStatus.FULL) {
            return new ChunkFullTask(this, this.world, chunkX, chunkZ, chunkHolder, chunk, initialPriority);
        }
        return new ChunkUpgradeGenericStatusTask(this, this.world, chunkX, chunkZ, chunk, neighbours, toStatus, initialPriority);
    }
    
    ChunkProgressionTask schedule(final int chunkX, final int chunkZ, final ChunkStatus targetStatus, final NewChunkHolder chunkHolder, final List<ChunkProgressionTask> allTasks) {
        return this.schedule(chunkX, chunkZ, targetStatus, chunkHolder, allTasks, chunkHolder.getEffectivePriority(Priority.NORMAL));
    }
    
    private ChunkProgressionTask schedule(final int chunkX, final int chunkZ, final ChunkStatus targetStatus, final NewChunkHolder chunkHolder, final List<ChunkProgressionTask> allTasks, final Priority minPriority) {
        if (!this.schedulingLockArea.isHeldByCurrentThread(chunkX, chunkZ, getAccessRadius(targetStatus))) {
            throw new IllegalStateException("Not holding scheduling lock");
        }
        if (chunkHolder.hasGenerationTask()) {
            chunkHolder.upgradeGenTarget(targetStatus);
            return null;
        }
        final Priority requestedPriority = Priority.max(minPriority, chunkHolder.getEffectivePriority(Priority.NORMAL));
        final ChunkStatus currentGenStatus = chunkHolder.getCurrentGenStatus();
        final ChunkAccess chunk = chunkHolder.getCurrentChunk();
        List<NewChunkHolder> chunkHolderNeighbours = null;
        if (currentGenStatus == null) {
            final ChunkProgressionTask task = this.createTask(chunkX, chunkZ, chunk, chunkHolder, null, ChunkStatus.EMPTY, requestedPriority);
            allTasks.add(task);
            chunkHolderNeighbours = new ArrayList<NewChunkHolder>(1);
            chunkHolderNeighbours.add(chunkHolder);
            chunkHolder.setGenerationTarget(targetStatus);
            chunkHolder.setGenerationTask(task, ChunkStatus.EMPTY, chunkHolderNeighbours);
            return task;
        }
        if (currentGenStatus.isOrAfter(targetStatus)) {
            return null;
        }
        chunkHolder.setGenerationTarget(targetStatus);
        final ChunkStatus chunkRealStatus = chunk.getPersistedStatus();
        final ChunkStatus toStatus = currentGenStatus.moonrise$getNextStatus();
        final ChunkPyramid chunkPyramid = chunkRealStatus.isOrAfter(toStatus) ? ChunkPyramid.LOADING_PYRAMID : ChunkPyramid.GENERATION_PYRAMID;
        final ChunkStep chunkStep = chunkPyramid.getStepTo(toStatus);
        final int neighbourReadRadius = Math.max(0, chunkStep.getAccumulatedRadiusOf(ChunkStatus.EMPTY));
        boolean unGeneratedNeighbours = false;
        if (neighbourReadRadius > 0) {
            final ChunkMap chunkMap = this.world.getChunkSource().chunkMap;
            for (final long pos : ParallelSearchRadiusIteration.getSearchIteration(neighbourReadRadius)) {
                final int x = CoordinateUtils.getChunkX(pos);
                final int z = CoordinateUtils.getChunkZ(pos);
                final int radius = Math.max(Math.abs(x), Math.abs(z));
                final ChunkStatus requiredNeighbourStatus = chunkStep.moonrise$getRequiredStatusAtRadius(radius);
                unGeneratedNeighbours |= this.checkNeighbour(chunkX + x, chunkZ + z, requiredNeighbourStatus, chunkHolder, allTasks, requestedPriority);
            }
        }
        if (unGeneratedNeighbours) {
            chunkHolder.recalculateNeighbourPriorities();
            return null;
        }
        final List<NewChunkHolder> chunkHolderNeighbours2 = new ArrayList<NewChunkHolder>((2 * neighbourReadRadius + 1) * (2 * neighbourReadRadius + 1));
        final StaticCache2D<GenerationChunkHolder> neighbours = (StaticCache2D<GenerationChunkHolder>)StaticCache2D.create(chunkX, chunkZ, neighbourReadRadius, (nx, nz) -> {
            final NewChunkHolder holder = (nx == chunkX && nz == chunkZ) ? chunkHolder : this.chunkHolderManager.getChunkHolder(nx, nz);
            chunkHolderNeighbours.add(holder);
            return holder.vanillaChunkHolder;
        });
        final ChunkProgressionTask task2 = this.createTask(chunkX, chunkZ, chunk, chunkHolder, neighbours, toStatus, chunkHolder.getEffectivePriority(Priority.NORMAL));
        allTasks.add(task2);
        chunkHolder.setGenerationTask(task2, toStatus, chunkHolderNeighbours2);
        return task2;
    }
    
    private boolean checkNeighbour(final int chunkX, final int chunkZ, final ChunkStatus requiredStatus, final NewChunkHolder center, final List<ChunkProgressionTask> tasks, final Priority minPriority) {
        final NewChunkHolder chunkHolder = this.chunkHolderManager.getChunkHolder(chunkX, chunkZ);
        if (chunkHolder == null) {
            throw new IllegalStateException("Missing chunkholder when required");
        }
        final ChunkStatus holderStatus = chunkHolder.getCurrentGenStatus();
        if (holderStatus != null && holderStatus.isOrAfter(requiredStatus)) {
            return false;
        }
        if (chunkHolder.hasFailedGeneration()) {
            return true;
        }
        center.addGenerationBlockingNeighbour(chunkHolder);
        chunkHolder.addWaitingNeighbour(center, requiredStatus);
        if (chunkHolder.upgradeGenTarget(requiredStatus)) {
            return true;
        }
        this.schedule(chunkX, chunkZ, requiredStatus, chunkHolder, tasks, minPriority);
        return true;
    }
    
    @Deprecated
    public PrioritisedExecutor.PrioritisedTask scheduleChunkTask(final Runnable run) {
        return this.scheduleChunkTask(run, Priority.NORMAL);
    }
    
    @Deprecated
    public PrioritisedExecutor.PrioritisedTask scheduleChunkTask(final Runnable run, final Priority priority) {
        return this.mainThreadExecutor.queueTask(run, priority);
    }
    
    public PrioritisedExecutor.PrioritisedTask createChunkTask(final int chunkX, final int chunkZ, final Runnable run) {
        return this.createChunkTask(chunkX, chunkZ, run, Priority.NORMAL);
    }
    
    public PrioritisedExecutor.PrioritisedTask createChunkTask(final int chunkX, final int chunkZ, final Runnable run, final Priority priority) {
        return this.mainThreadExecutor.createTask(run, priority);
    }
    
    public PrioritisedExecutor.PrioritisedTask scheduleChunkTask(final int chunkX, final int chunkZ, final Runnable run) {
        return this.scheduleChunkTask(chunkX, chunkZ, run, Priority.NORMAL);
    }
    
    public PrioritisedExecutor.PrioritisedTask scheduleChunkTask(final int chunkX, final int chunkZ, final Runnable run, final Priority priority) {
        return this.mainThreadExecutor.queueTask(run, priority);
    }
    
    public boolean halt(final boolean sync, final long maxWaitNS) {
        this.parallelGenExecutor.halt();
        this.loadExecutor.halt();
        if (sync) {
            final long time = System.nanoTime();
            long failures = 9L;
            while (this.parallelGenExecutor.isActive() || this.loadExecutor.isActive()) {
                if (System.nanoTime() - time >= maxWaitNS) {
                    return false;
                }
                failures = ConcurrentUtil.linearLongBackoff(failures, 500000L, 50000000L);
            }
            return true;
        }
        return true;
    }
    
    public boolean haltIO(final boolean sync, final long maxWaitNS) {
        this.ioExecutor.halt();
        this.saveExecutor.halt();
        this.compressionExecutor.halt();
        if (sync) {
            final long time = System.nanoTime();
            long failures = 9L;
            while (this.ioExecutor.isActive() || this.saveExecutor.isActive() || this.compressionExecutor.isActive()) {
                if (System.nanoTime() - time >= maxWaitNS) {
                    return false;
                }
                failures = ConcurrentUtil.linearLongBackoff(failures, 500000L, 50000000L);
            }
            return true;
        }
        return true;
    }
    
    public static void pushChunkWait(final ServerLevel world, final int chunkX, final int chunkZ) {
        synchronized (ChunkTaskScheduler.WAITING_CHUNKS) {
            ChunkTaskScheduler.WAITING_CHUNKS.push(new ChunkInfo(chunkX, chunkZ, world));
        }
    }
    
    public static void popChunkWait() {
        synchronized (ChunkTaskScheduler.WAITING_CHUNKS) {
            ChunkTaskScheduler.WAITING_CHUNKS.pop();
        }
    }
    
    public static ChunkInfo[] getChunkInfos() {
        synchronized (ChunkTaskScheduler.WAITING_CHUNKS) {
            return ChunkTaskScheduler.WAITING_CHUNKS.toArray(new ChunkInfo[0]);
        }
    }
    
    private static JsonObject debugPlayer(final ServerPlayer player) {
        final Level world = player.level();
        final JsonObject ret = new JsonObject();
        ret.addProperty("name", player.getScoreboardName());
        ret.addProperty("uuid", player.getUUID().toString());
        ret.addProperty("real", player.moonrise$isRealPlayer());
        ret.addProperty("world-name", WorldUtil.getWorldName(world));
        final Vec3 pos = player.position();
        ret.addProperty("x", pos.x);
        ret.addProperty("y", pos.y);
        ret.addProperty("z", pos.z);
        final Entity.RemovalReason removalReason = player.getRemovalReason();
        ret.addProperty("removal-reason", (removalReason == null) ? "null" : removalReason.name());
        ret.add("view-distances", player.moonrise$getViewDistanceHolder().toJson());
        return ret;
    }
    
    public JsonObject getDebugJson() {
        final JsonObject ret = new JsonObject();
        ret.addProperty("lock_shift", this.getChunkSystemLockShift());
        ret.addProperty("ticket_shift", 6);
        ret.addProperty("region_shift", this.world.moonrise$getRegionChunkShift());
        ret.addProperty("name", WorldUtil.getWorldName(this.world));
        ret.addProperty("view-distance", this.world.moonrise$getPlayerChunkLoader().getAPIViewDistance());
        ret.addProperty("tick-distance", this.world.moonrise$getPlayerChunkLoader().getAPITickDistance());
        ret.addProperty("send-distance", this.world.moonrise$getPlayerChunkLoader().getAPISendViewDistance());
        final JsonArray players = new JsonArray();
        ret.add("players", players);
        for (final ServerPlayer player : this.world.players()) {
            players.add(debugPlayer(player));
        }
        ret.add("chunk-holder-manager", this.chunkHolderManager.getDebugJson());
        return ret;
    }
    
    public static JsonObject debugAllWorlds(final MinecraftServer server) {
        final JsonObject ret = new JsonObject();
        ret.addProperty("data-version", 2);
        final JsonArray allPlayers = new JsonArray();
        ret.add("all-players", allPlayers);
        for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
            allPlayers.add(debugPlayer(player));
        }
        final JsonArray chunkWaitInfos = new JsonArray();
        ret.add("chunk-wait-infos", chunkWaitInfos);
        for (final ChunkInfo info : getChunkInfos()) {
            chunkWaitInfos.add(info.toJson());
        }
        final JsonArray worlds = new JsonArray();
        ret.add("worlds", worlds);
        for (final ServerLevel world : server.getAllLevels()) {
            worlds.add(world.moonrise$getChunkTaskScheduler().getDebugJson());
        }
        return ret;
    }
    
    public static File getChunkDebugFile() {
        return new File(new File(new File("."), "debug"), "chunks-" + DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.now()) + ".txt");
    }
    
    public static void dumpAllChunkLoadInfo(final MinecraftServer server, final boolean writeDebugInfo) {
        final ChunkInfo[] chunkInfos = getChunkInfos();
        if (chunkInfos.length > 0) {
            ChunkTaskScheduler.LOGGER.error("Chunk wait task info below: ");
            final ChunkInfo[] array = chunkInfos;
            for (int length = array.length, i = 0; i < length; ++i) {
                final ChunkInfo chunkInfo = array[i];
                final NewChunkHolder holder = chunkInfo.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(chunkInfo.chunkX, chunkInfo.chunkZ);
                ChunkTaskScheduler.LOGGER.error("Chunk wait: " + String.valueOf(chunkInfo));
                ChunkTaskScheduler.LOGGER.error("Chunk holder: " + String.valueOf(holder));
            }
            if (writeDebugInfo) {
                final File file = getChunkDebugFile();
                ChunkTaskScheduler.LOGGER.error("Writing chunk information dump to " + String.valueOf(file));
                try {
                    JsonUtil.writeJson(debugAllWorlds(server), file);
                    ChunkTaskScheduler.LOGGER.error("Successfully written chunk information!");
                }
                catch (final Throwable thr) {
                    ChunkTaskScheduler.LOGGER.error("Failed to dump chunk information to file " + file.toString(), thr);
                }
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        CHUNK_LOAD = ChunkSystemTicketType.create("chunk_system:chunk_load", Long::compareTo);
        CHUNK_LOAD_IDS = new AtomicLong();
        NON_FULL_CHUNK_LOAD = ChunkSystemTicketType.create("chunk_system:non_full_load", Long::compareTo);
        NON_FULL_CHUNK_LOAD_IDS = new AtomicLong();
        ENTITY_LOAD = ChunkSystemTicketType.create("chunk_system:entity_load", Long::compareTo);
        ENTITY_LOAD_IDS = new AtomicLong();
        POI_LOAD = ChunkSystemTicketType.create("chunk_system:poi_load", Long::compareTo);
        POI_LOAD_IDS = new AtomicLong();
        CHUNK_RELIGHT = ChunkSystemTicketType.create("starlight:chunk_relight", Long::compareTo);
        CHUNK_RELIGHT_IDS = new AtomicLong();
        ChunkStatus.EMPTY.moonrise$setWriteRadius(0);
        ChunkStatus.STRUCTURE_STARTS.moonrise$setWriteRadius(0);
        ChunkStatus.STRUCTURE_REFERENCES.moonrise$setWriteRadius(0);
        ChunkStatus.BIOMES.moonrise$setWriteRadius(0);
        ChunkStatus.NOISE.moonrise$setWriteRadius(0);
        ChunkStatus.SURFACE.moonrise$setWriteRadius(0);
        ChunkStatus.CARVERS.moonrise$setWriteRadius(0);
        ChunkStatus.FEATURES.moonrise$setWriteRadius(1);
        ChunkStatus.INITIALIZE_LIGHT.moonrise$setWriteRadius(0);
        ChunkStatus.LIGHT.moonrise$setWriteRadius(2);
        ChunkStatus.SPAWN.moonrise$setWriteRadius(0);
        ChunkStatus.FULL.moonrise$setWriteRadius(0);
        ChunkStatus.EMPTY.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.STRUCTURE_REFERENCES.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.BIOMES.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.NOISE.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.SURFACE.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.CARVERS.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.FEATURES.moonrise$setEmptyLoadStatus(true);
        ChunkStatus.SPAWN.moonrise$setEmptyLoadStatus(true);
        final List<ChunkStatus> parallelCapableStatus = Arrays.asList(ChunkStatus.EMPTY, ChunkStatus.STRUCTURE_STARTS, ChunkStatus.STRUCTURE_REFERENCES, ChunkStatus.BIOMES, ChunkStatus.NOISE, ChunkStatus.SURFACE, ChunkStatus.CARVERS, ChunkStatus.INITIALIZE_LIGHT);
        for (final ChunkStatus status : parallelCapableStatus) {
            status.moonrise$setParallelCapable(true);
        }
        ACCESS_RADIUS_TABLE_LOAD = new int[ChunkStatus.getStatusList().size()];
        ACCESS_RADIUS_TABLE_GEN = new int[ChunkStatus.getStatusList().size()];
        ACCESS_RADIUS_TABLE = new int[ChunkStatus.getStatusList().size()];
        Arrays.fill(ChunkTaskScheduler.ACCESS_RADIUS_TABLE_LOAD, -1);
        Arrays.fill(ChunkTaskScheduler.ACCESS_RADIUS_TABLE_GEN, -1);
        Arrays.fill(ChunkTaskScheduler.ACCESS_RADIUS_TABLE, -1);
        final List<ChunkStatus> statuses = ChunkStatus.getStatusList();
        for (int i = 0, len = statuses.size(); i < len; ++i) {
            final ChunkStatus status2 = statuses.get(i);
            ChunkTaskScheduler.ACCESS_RADIUS_TABLE_LOAD[i] = getAccessRadius0(status2, ChunkPyramid.LOADING_PYRAMID);
            ChunkTaskScheduler.ACCESS_RADIUS_TABLE_GEN[i] = getAccessRadius0(status2, ChunkPyramid.GENERATION_PYRAMID);
            ChunkTaskScheduler.ACCESS_RADIUS_TABLE[i] = Math.max(ChunkTaskScheduler.ACCESS_RADIUS_TABLE_LOAD[i], ChunkTaskScheduler.ACCESS_RADIUS_TABLE_GEN[i]);
        }
        MAX_ACCESS_RADIUS = ChunkTaskScheduler.ACCESS_RADIUS_TABLE[ChunkTaskScheduler.ACCESS_RADIUS_TABLE.length - 1];
        WAITING_CHUNKS = new ArrayDeque<ChunkInfo>();
    }
    
    public static final class ChunkInfo
    {
        public final int chunkX;
        public final int chunkZ;
        public final ServerLevel world;
        
        public ChunkInfo(final int chunkX, final int chunkZ, final ServerLevel world) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.world = world;
        }
        
        public JsonObject toJson() {
            final JsonObject ret = new JsonObject();
            ret.addProperty("chunk-x", this.chunkX);
            ret.addProperty("chunk-z", this.chunkZ);
            ret.addProperty("world-name", WorldUtil.getWorldName(this.world));
            return ret;
        }
        
        @Override
        public String toString() {
            return "[( " + this.chunkX + "," + this.chunkZ + ") in '" + WorldUtil.getWorldName(this.world) + "']";
        }
    }
}
