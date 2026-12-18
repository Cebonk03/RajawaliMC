// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.io;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import java.util.concurrent.atomic.AtomicLong;
import ca.spottedleaf.concurrentutil.executor.queue.AreaDependentQueue;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.chunk.storage.RegionFile;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.lang.invoke.VarHandle;
import org.slf4j.LoggerFactory;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import ca.spottedleaf.concurrentutil.executor.Cancellable;
import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import com.universeprojects.config.UniverseConfig;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.completable.Completable;
import java.util.Objects;
import ca.spottedleaf.concurrentutil.completable.CallbackCompletable;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import net.minecraft.nbt.CompoundTag;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import net.minecraft.server.MinecraftServer;
import java.io.IOException;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

public final class MoonriseRegionFileIO
{
    private static final Logger LOGGER;
    private static final RegionFileType[] CACHED_REGIONFILE_TYPES;
    
    public static RegionDataController getControllerFor(final ServerLevel world, final RegionFileType type) {
        switch (type.ordinal()) {
            case 0: {
                return world.moonrise$getChunkDataController();
            }
            case 1: {
                return world.moonrise$getPoiChunkDataController();
            }
            case 2: {
                return world.moonrise$getEntityChunkDataController();
            }
            default: {
                throw new IllegalStateException("Unknown controller type " + String.valueOf(type));
            }
        }
    }
    
    public static void flushRegionStorages(final ServerLevel world) throws IOException {
        for (final RegionFileType type : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
            flushRegionStorages(world, type);
        }
    }
    
    public static void flushRegionStorages(final ServerLevel world, final RegionFileType type) throws IOException {
        getControllerFor(world, type).getCache().flush();
    }
    
    public static void flush(final MinecraftServer server) {
        for (final ServerLevel world : server.levelsArray) {
            flush(world);
        }
    }
    
    public static void flush(final ServerLevel world) {
        for (final RegionFileType regionFileType : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
            flush(world, regionFileType);
        }
    }
    
    public static void flush(final ServerLevel world, final RegionFileType type) {
        final RegionDataController taskController = getControllerFor(world, type);
        long failures = 1L;
        while (taskController.hasTasks()) {
            Thread.yield();
            failures = ConcurrentUtil.linearLongBackoff(failures, 125000L, 5000000L);
        }
    }
    
    public static void partialFlush(final ServerLevel world, final int tasksRemaining) {
        long failures = 1L;
        while (true) {
            long totalTasks = 0L;
            for (final RegionFileType regionFileType : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
                totalTasks += getControllerFor(world, regionFileType).getTotalWorkingTasks();
            }
            if (totalTasks <= tasksRemaining) {
                break;
            }
            Thread.yield();
            failures = ConcurrentUtil.linearLongBackoff(failures, 125000L, 5000000L);
        }
    }
    
    public static Priority getIOBlockingPriorityForCurrentThread() {
        if (TickThread.isTickThread()) {
            return Priority.BLOCKING;
        }
        return Priority.HIGHEST;
    }
    
    public static Priority getPriority(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type) {
        final RegionDataController taskController = getControllerFor(world, type);
        final ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (task == null) {
            return Priority.COMPLETING;
        }
        return task.getPriority();
    }
    
    public static void setPriority(final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
        for (final RegionFileType type : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
            setPriority(world, chunkX, chunkZ, type, priority);
        }
    }
    
    public static void setPriority(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final Priority priority) {
        final RegionDataController taskController = getControllerFor(world, type);
        final ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (task != null) {
            task.setPriority(priority);
        }
    }
    
    public static void raisePriority(final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
        for (final RegionFileType type : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
            raisePriority(world, chunkX, chunkZ, type, priority);
        }
    }
    
    public static void raisePriority(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final Priority priority) {
        final RegionDataController taskController = getControllerFor(world, type);
        final ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (task != null) {
            task.raisePriority(priority);
        }
    }
    
    public static void lowerPriority(final ServerLevel world, final int chunkX, final int chunkZ, final Priority priority) {
        for (final RegionFileType type : MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES) {
            lowerPriority(world, chunkX, chunkZ, type, priority);
        }
    }
    
    public static void lowerPriority(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final Priority priority) {
        final RegionDataController taskController = getControllerFor(world, type);
        final ChunkIOTask task = taskController.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
        if (task != null) {
            task.lowerPriority(priority);
        }
    }
    
    public static void scheduleSave(final ServerLevel world, final int chunkX, final int chunkZ, final CompoundTag data, final RegionFileType type) {
        scheduleSave(world, chunkX, chunkZ, data, type, Priority.NORMAL);
    }
    
    public static void scheduleSave(final ServerLevel world, final int chunkX, final int chunkZ, final CompoundTag data, final RegionFileType type, final Priority priority) {
        scheduleSave(world, chunkX, chunkZ, consumer -> consumer.accept(data, null), null, type, priority);
    }
    
    public static void scheduleSave(final ServerLevel world, final int chunkX, final int chunkZ, final CallbackCompletable<CompoundTag> completable, final PrioritisedExecutor.PrioritisedTask writeTask, final RegionFileType type, final Priority priority) {
        Objects.requireNonNull(completable);
        scheduleSave(world, chunkX, chunkZ, completable::addWaiter, writeTask, type, priority);
    }
    
    public static void scheduleSave(final ServerLevel world, final int chunkX, final int chunkZ, final Completable<CompoundTag> completable, final PrioritisedExecutor.PrioritisedTask writeTask, final RegionFileType type, final Priority priority) {
        Objects.requireNonNull(completable);
        scheduleSave(world, chunkX, chunkZ, completable::whenComplete, writeTask, type, priority);
    }
    
    private static void scheduleSave(final ServerLevel world, final int chunkX, final int chunkZ, final Consumer<BiConsumer<CompoundTag, Throwable>> scheduler, final PrioritisedExecutor.PrioritisedTask writeTask, final RegionFileType type, final Priority priority) {
        if (UniverseConfig.disableWorldDataSaving) {
            return;
        }
        final RegionDataController taskController = getControllerFor(world, type);
        final boolean[] created = { false };
        final ChunkIOTask.InProgressWrite write = new ChunkIOTask.InProgressWrite(writeTask);
        final ChunkIOTask task = taskController.chunkTasks.compute(CoordinateUtils.getChunkKey(chunkX, chunkZ), (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkIOTask, ? extends ChunkIOTask>)((keyInMap, taskRunning) -> {
            if (taskRunning == null || taskRunning.failedWrite) {
                final ChunkIOTask newTask = new ChunkIOTask(world, taskController, chunkX, chunkZ, priority, new ChunkIOTask.InProgressRead());
                newTask.pushPendingWrite(write);
                created[0] = true;
                return newTask;
            }
            taskRunning.pushPendingWrite(write);
            return taskRunning;
        }));
        write.schedule(task, scheduler);
        if (created[0]) {
            taskController.startTask(task);
            task.scheduleWriteCompress();
        }
        else {
            task.raisePriority(priority);
        }
    }
    
    public static Cancellable loadAllChunkData(final ServerLevel world, final int chunkX, final int chunkZ, final Consumer<RegionFileData> onComplete, final boolean intendingToBlock) {
        return loadAllChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, Priority.NORMAL);
    }
    
    public static Cancellable loadAllChunkData(final ServerLevel world, final int chunkX, final int chunkZ, final Consumer<RegionFileData> onComplete, final boolean intendingToBlock, final Priority priority) {
        return loadChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, priority, MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES);
    }
    
    public static Cancellable loadChunkData(final ServerLevel world, final int chunkX, final int chunkZ, final Consumer<RegionFileData> onComplete, final boolean intendingToBlock, final RegionFileType... types) {
        return loadChunkData(world, chunkX, chunkZ, onComplete, intendingToBlock, Priority.NORMAL, types);
    }
    
    public static Cancellable loadChunkData(final ServerLevel world, final int chunkX, final int chunkZ, final Consumer<RegionFileData> onComplete, final boolean intendingToBlock, final Priority priority, final RegionFileType... types) {
        if (types == null) {
            throw new NullPointerException("Types cannot be null");
        }
        if (types.length == 0) {
            throw new IllegalArgumentException("Types cannot be empty");
        }
        final RegionFileData ret = new RegionFileData();
        final Cancellable[] reads = new CancellableRead[types.length];
        final AtomicInteger completions = new AtomicInteger();
        for (int expectedCompletions = types.length, i = 0; i < expectedCompletions; ++i) {
            final RegionFileType type = types[i];
            reads[i] = loadDataAsync(world, chunkX, chunkZ, type, (data, throwable) -> {
                if (throwable != null) {
                    ret.setThrowable(type, throwable);
                }
                else {
                    ret.setData(type, data);
                }
                if (completions.incrementAndGet() == expectedCompletions) {
                    onComplete.accept(ret);
                }
                return;
            }, intendingToBlock, priority);
        }
        return new CancellableReads(reads);
    }
    
    public static Completable<CompoundTag> loadDataAsync(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final boolean intendingToBlock) {
        return loadDataAsync(world, chunkX, chunkZ, type, intendingToBlock, Priority.NORMAL);
    }
    
    public static Completable<CompoundTag> loadDataAsync(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final boolean intendingToBlock, final Priority priority) {
        final Completable<CompoundTag> ret = (Completable<CompoundTag>)new Completable();
        loadDataAsync(world, chunkX, chunkZ, type, (res, thr) -> {
            if (thr != null) {
                ret.completeExceptionally(thr);
            }
            else {
                ret.complete((Object)res);
            }
            return;
        }, intendingToBlock, priority);
        return ret;
    }
    
    public static Cancellable loadDataAsync(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final BiConsumer<CompoundTag, Throwable> onComplete, final boolean intendingToBlock) {
        return loadDataAsync(world, chunkX, chunkZ, type, onComplete, intendingToBlock, Priority.NORMAL);
    }
    
    public static Cancellable loadDataAsync(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final BiConsumer<CompoundTag, Throwable> onComplete, final boolean intendingToBlock, final Priority priority) {
        final RegionDataController taskController = getControllerFor(world, type);
        final ImmediateCallbackCompletion callbackInfo = new ImmediateCallbackCompletion();
        final long key = CoordinateUtils.getChunkKey(chunkX, chunkZ);
        final BiLong1Function<ChunkIOTask, ChunkIOTask> compute = (BiLong1Function<ChunkIOTask, ChunkIOTask>)((keyInMap, running) -> {
            if (running == null) {
                final ChunkIOTask newTask = new ChunkIOTask(world, taskController, chunkX, chunkZ, priority, new ChunkIOTask.InProgressRead());
                newTask.inProgressRead.addToAsyncWaiters(onComplete);
                callbackInfo.tasksNeedReadScheduling = true;
                return newTask;
            }
            final ChunkIOTask.InProgressWrite pendingWrite = running.inProgressWrite;
            if (pendingWrite == null) {
                if (!running.inProgressRead.addToAsyncWaiters(onComplete)) {
                    callbackInfo.data = running.inProgressRead.value;
                    callbackInfo.throwable = running.inProgressRead.throwable;
                    callbackInfo.completeNow = true;
                    return running;
                }
                callbackInfo.read = running.inProgressRead;
                return running;
            }
            else {
                if (!pendingWrite.addToAsyncWaiters(onComplete)) {
                    callbackInfo.data = pendingWrite.value;
                    callbackInfo.throwable = pendingWrite.throwable;
                    callbackInfo.completeNow = true;
                    return running;
                }
                callbackInfo.write = pendingWrite;
                return running;
            }
        });
        final ChunkIOTask ret = taskController.chunkTasks.compute(key, compute);
        if (callbackInfo.tasksNeedReadScheduling) {
            taskController.startTask(ret);
            ret.scheduleReadIO();
        }
        else if (callbackInfo.completeNow) {
            try {
                onComplete.accept((callbackInfo.data == null) ? null : callbackInfo.data.copy(), callbackInfo.throwable);
            }
            catch (final Throwable thr) {
                MoonriseRegionFileIO.LOGGER.error("Callback " + ConcurrentUtil.genericToString(onComplete) + " synchronously failed to handle chunk data for task " + ret.toString(), thr);
            }
        }
        else {
            ret.raisePriority(priority);
        }
        return new CancellableRead(onComplete, callbackInfo.read, callbackInfo.write);
    }
    
    public static CompoundTag loadData(final ServerLevel world, final int chunkX, final int chunkZ, final RegionFileType type, final Priority priority) throws IOException {
        final CompletableFuture<CompoundTag> ret = new CompletableFuture<CompoundTag>();
        loadDataAsync(world, chunkX, chunkZ, type, (compound, thr) -> {
            if (thr != null) {
                ret.completeExceptionally(thr);
            }
            else {
                ret.complete(compound);
            }
            return;
        }, true, priority);
        try {
            return ret.join();
        }
        catch (final CompletionException ex) {
            throw new IOException(ex);
        }
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(MoonriseRegionFileIO.class);
        CACHED_REGIONFILE_TYPES = RegionFileType.values();
    }
    
    public enum RegionFileType
    {
        CHUNK_DATA, 
        POI_DATA, 
        ENTITY_DATA;
    }
    
    public static final class RegionFileData
    {
        private final boolean[] hasResult;
        private final CompoundTag[] data;
        private final Throwable[] throwables;
        
        public RegionFileData() {
            this.hasResult = new boolean[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];
            this.data = new CompoundTag[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];
            this.throwables = new Throwable[MoonriseRegionFileIO.CACHED_REGIONFILE_TYPES.length];
        }
        
        public void setData(final RegionFileType type, final CompoundTag data) {
            final int index = type.ordinal();
            if (this.hasResult[index]) {
                throw new IllegalArgumentException("Result already exists for type " + String.valueOf(type));
            }
            this.hasResult[index] = true;
            this.data[index] = data;
        }
        
        public void setThrowable(final RegionFileType type, final Throwable throwable) {
            final int index = type.ordinal();
            if (this.hasResult[index]) {
                throw new IllegalArgumentException("Result already exists for type " + String.valueOf(type));
            }
            this.hasResult[index] = true;
            this.throwables[index] = throwable;
        }
        
        public boolean hasResult(final RegionFileType type) {
            return this.hasResult[type.ordinal()];
        }
        
        public CompoundTag getData(final RegionFileType type) {
            final int index = type.ordinal();
            if (!this.hasResult[index]) {
                throw new IllegalArgumentException("Result does not exist for type " + String.valueOf(type));
            }
            return this.data[index];
        }
        
        public Throwable getThrowable(final RegionFileType type) {
            final int index = type.ordinal();
            if (!this.hasResult[index]) {
                throw new IllegalArgumentException("Result does not exist for type " + String.valueOf(type));
            }
            return this.throwables[index];
        }
    }
    
    private static final class ImmediateCallbackCompletion
    {
        private CompoundTag data;
        private Throwable throwable;
        private boolean completeNow;
        private boolean tasksNeedReadScheduling;
        private ChunkIOTask.InProgressRead read;
        private ChunkIOTask.InProgressWrite write;
    }
    
    private static final class CancellableRead implements Cancellable
    {
        private BiConsumer<CompoundTag, Throwable> callback;
        private ChunkIOTask.InProgressRead read;
        private ChunkIOTask.InProgressWrite write;
        
        private CancellableRead(final BiConsumer<CompoundTag, Throwable> callback, final ChunkIOTask.InProgressRead read, final ChunkIOTask.InProgressWrite write) {
            this.callback = callback;
            this.read = read;
            this.write = write;
        }
        
        @Override
        public boolean cancel() {
            final BiConsumer<CompoundTag, Throwable> callback = this.callback;
            final ChunkIOTask.InProgressRead read = this.read;
            final ChunkIOTask.InProgressWrite write = this.write;
            if (callback == null || (read == null && write == null)) {
                return false;
            }
            this.callback = null;
            this.read = null;
            this.write = null;
            if (read != null) {
                return read.cancel(callback);
            }
            if (write != null) {
                return write.cancel(callback);
            }
            throw new InternalError();
        }
    }
    
    private static final class CancellableReads implements Cancellable
    {
        private Cancellable[] reads;
        private static final VarHandle READS_HANDLE;
        
        private CancellableReads(final Cancellable[] reads) {
            this.reads = reads;
        }
        
        @Override
        public boolean cancel() {
            final Cancellable[] reads = CancellableReads.READS_HANDLE.getAndSet(this, (Cancellable[])null);
            if (reads == null) {
                return false;
            }
            boolean ret = false;
            for (final Cancellable read : reads) {
                ret |= read.cancel();
            }
            return ret;
        }
        
        static {
            READS_HANDLE = ConcurrentUtil.getVarHandle(CancellableReads.class, "reads", Cancellable[].class);
        }
    }
    
    private static final class ChunkIOTask
    {
        private final ServerLevel world;
        private final RegionDataController regionDataController;
        private final int chunkX;
        private final int chunkZ;
        private Priority priority;
        private PrioritisedExecutor.PrioritisedTask currentTask;
        private final InProgressRead inProgressRead;
        private volatile InProgressWrite inProgressWrite;
        private final ReferenceOpenHashSet<InProgressWrite> allPendingWrites;
        private RegionDataController.ReadData readData;
        private RegionDataController.WriteData writeData;
        private boolean failedWrite;
        
        public ChunkIOTask(final ServerLevel world, final RegionDataController regionDataController, final int chunkX, final int chunkZ, final Priority priority, final InProgressRead inProgressRead) {
            this.allPendingWrites = new ReferenceOpenHashSet<InProgressWrite>();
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
        
        private void updatePriority(final Priority priority) {
            this.priority = priority;
            if (this.currentTask != null) {
                this.currentTask.setPriority(priority);
            }
            for (final InProgressWrite write : this.allPendingWrites) {
                if (write.writeTask != null) {
                    write.writeTask.setPriority(priority);
                }
            }
        }
        
        public boolean setPriority(final Priority priority) {
            synchronized (this) {
                if (this.priority == priority) {
                    return false;
                }
                this.updatePriority(priority);
                return true;
            }
        }
        
        public boolean raisePriority(final Priority priority) {
            synchronized (this) {
                if (this.priority.isHigherOrEqualPriority(priority)) {
                    return false;
                }
                this.updatePriority(priority);
                return true;
            }
        }
        
        public boolean lowerPriority(final Priority priority) {
            synchronized (this) {
                if (this.priority.isLowerOrEqualPriority(priority)) {
                    return false;
                }
                this.updatePriority(priority);
                return true;
            }
        }
        
        private void pushPendingWrite(final InProgressWrite write) {
            this.inProgressWrite = write;
            synchronized (this) {
                this.allPendingWrites.add(write);
                if (write.writeTask != null) {
                    write.writeTask.setPriority(this.priority);
                }
            }
        }
        
        private void pendingWriteComplete(final InProgressWrite write) {
            synchronized (this) {
                this.allPendingWrites.remove(write);
            }
        }
        
        public void scheduleReadIO() {
            final PrioritisedExecutor.PrioritisedTask task;
            synchronized (this) {
                task = this.regionDataController.createRegionIoTask(this.chunkX, this.chunkZ, this::performReadIO, this.priority);
                this.currentTask = task;
            }
            task.queue();
        }
        
        private void performReadIO() {
            final InProgressRead read = this.inProgressRead;
            final long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
            final boolean[] canRead = { true };
            if (read.hasNoWaiters()) {
                final ChunkIOTask inMap = this.regionDataController.chunkTasks.compute(chunkKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkIOTask, ? extends ChunkIOTask>)((keyInMap, valueInMap) -> {
                    if (valueInMap == null) {
                        throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                    }
                    if (valueInMap != this) {
                        throw new IllegalStateException("Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!");
                    }
                    if (!read.hasNoWaiters()) {
                        return valueInMap;
                    }
                    canRead[0] = false;
                    if (valueInMap.inProgressWrite != null) {
                        return valueInMap;
                    }
                    return null;
                }));
                if (inMap == null) {
                    this.regionDataController.endTask(this);
                    return;
                }
            }
            if (canRead[0]) {
                RegionDataController.ReadData readData = null;
                Throwable throwable = null;
                try {
                    readData = this.regionDataController.readData(this.chunkX, this.chunkZ);
                }
                catch (final Throwable thr) {
                    throwable = thr;
                    MoonriseRegionFileIO.LOGGER.error("Failed to read chunk data for task: " + this.toString(), thr);
                }
                if (throwable != null) {
                    this.finishRead(null, throwable);
                }
                else {
                    switch (readData.result().ordinal()) {
                        case 0:
                        case 2: {
                            this.finishRead(readData.syncRead(), null);
                            break;
                        }
                        case 1: {
                            this.readData = readData;
                            this.scheduleReadDecompress();
                            return;
                        }
                        default: {
                            throw new IllegalStateException("Unknown state: " + String.valueOf(readData.result()));
                        }
                    }
                }
            }
            if (!this.tryAbortWrite()) {
                this.scheduleWriteCompress();
            }
        }
        
        private void scheduleReadDecompress() {
            final PrioritisedExecutor.PrioritisedTask task;
            synchronized (this) {
                task = this.regionDataController.compressionExecutor.createTask(this::performReadDecompress, this.priority);
                this.currentTask = task;
            }
            task.queue();
        }
        
        private void performReadDecompress() {
            final RegionDataController.ReadData readData = this.readData;
            this.readData = null;
            CompoundTag compoundTag = null;
            Throwable throwable = null;
            try {
                compoundTag = this.regionDataController.finishRead(this.chunkX, this.chunkZ, readData);
            }
            catch (final Throwable thr) {
                throwable = thr;
                MoonriseRegionFileIO.LOGGER.error("Failed to decompress chunk data for task: " + this.toString(), thr);
            }
            if (throwable == null && compoundTag == null) {
                this.scheduleReadIO();
                return;
            }
            this.finishRead(compoundTag, throwable);
            if (!this.tryAbortWrite()) {
                this.scheduleWriteCompress();
            }
        }
        
        private void finishRead(final CompoundTag compoundTag, final Throwable throwable) {
            this.inProgressRead.complete(this, compoundTag, throwable);
        }
        
        public void scheduleWriteCompress() {
            final InProgressWrite inProgressWrite = this.inProgressWrite;
            final PrioritisedExecutor.PrioritisedTask task;
            synchronized (this) {
                task = this.regionDataController.compressionExecutor.createTask(() -> this.performWriteCompress(inProgressWrite), this.priority);
                this.currentTask = task;
            }
            inProgressWrite.addToWaiters(this, (data, throwable) -> task.queue());
        }
        
        private boolean tryAbortWrite() {
            final long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
            if (this.inProgressWrite == null) {
                final ChunkIOTask inMap = this.regionDataController.chunkTasks.compute(chunkKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkIOTask, ? extends ChunkIOTask>)((keyInMap, valueInMap) -> {
                    if (valueInMap == null) {
                        throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                    }
                    if (valueInMap != this) {
                        throw new IllegalStateException("Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!");
                    }
                    if (valueInMap.inProgressWrite != null) {
                        return valueInMap;
                    }
                    return null;
                }));
                if (inMap == null) {
                    this.regionDataController.endTask(this);
                    return true;
                }
            }
            return false;
        }
        
        private void performWriteCompress(final InProgressWrite inProgressWrite) {
            if (!inProgressWrite.isComplete()) {
                throw new IllegalStateException("Should be writable");
            }
            RegionDataController.WriteData writeData = null;
            boolean failedWrite = false;
            if (inProgressWrite.throwable != null) {
                MoonriseRegionFileIO.LOGGER.error("Serialization task for chunk data failed: " + this.toString(), inProgressWrite.throwable);
            }
            else {
                try {
                    writeData = this.regionDataController.startWrite(this.chunkX, this.chunkZ, inProgressWrite.value);
                }
                catch (final Throwable thr) {
                    failedWrite = (thr instanceof IOException);
                    MoonriseRegionFileIO.LOGGER.error("Failed to write chunk data for task: " + this.toString(), thr);
                }
            }
            if (writeData != null) {
                this.writeData = writeData;
                this.scheduleWriteIO(inProgressWrite);
                return;
            }
            if (this.tryCompleteWrite(inProgressWrite, failedWrite)) {
                return;
            }
            this.scheduleWriteCompress();
        }
        
        private void scheduleWriteIO(final InProgressWrite inProgressWrite) {
            final PrioritisedExecutor.PrioritisedTask task;
            synchronized (this) {
                task = this.regionDataController.createRegionIoTask(this.chunkX, this.chunkZ, () -> this.runWriteIO(inProgressWrite), this.priority);
                this.currentTask = task;
            }
            task.queue();
        }
        
        private void runWriteIO(final InProgressWrite inProgressWrite) {
            final RegionDataController.WriteData writeData = this.writeData;
            this.writeData = null;
            boolean failedWrite = false;
            try {
                this.regionDataController.finishWrite(this.chunkX, this.chunkZ, writeData);
                if (this.world.paperConfig().chunks.flushRegionsOnSave) {
                    final RegionFile regionFile = this.regionDataController.getCache().moonrise$getRegionFileIfLoaded(this.chunkX, this.chunkZ);
                    if (regionFile != null) {
                        regionFile.flush();
                    }
                }
            }
            catch (final Throwable thr) {
                failedWrite = (thr instanceof IOException);
                MoonriseRegionFileIO.LOGGER.error("Failed to write chunk data for task: " + this.toString(), thr);
            }
            if (!this.tryCompleteWrite(inProgressWrite, failedWrite)) {
                this.scheduleWriteCompress();
            }
        }
        
        private boolean tryCompleteWrite(final InProgressWrite written, final boolean failedWrite) {
            final long chunkKey = CoordinateUtils.getChunkKey(this.chunkX, this.chunkZ);
            final boolean[] done = { false };
            this.regionDataController.chunkTasks.compute(chunkKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ChunkIOTask, ? extends ChunkIOTask>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    throw new IllegalStateException("Write completed concurrently, expected this task: " + this.toString() + ", report this!");
                }
                if (valueInMap != this) {
                    throw new IllegalStateException("Chunk task mismatch, expected this task: " + this.toString() + ", got: " + valueInMap.toString() + ", report this!");
                }
                if (valueInMap.inProgressWrite == written) {
                    valueInMap.failedWrite = failedWrite;
                    done[0] = true;
                    return failedWrite ? valueInMap : null;
                }
                return valueInMap;
            }));
            if (done[0]) {
                this.regionDataController.endTask(this);
                return true;
            }
            return false;
        }
        
        @Override
        public String toString() {
            return "Task for world: '" + WorldUtil.getWorldName(this.world) + "' at (" + this.chunkX + "," + this.chunkZ + ") type: " + this.regionDataController.type.name() + ", hash: " + this.hashCode();
        }
        
        private static final class InProgressRead
        {
            private static final Logger LOGGER;
            private CompoundTag value;
            private Throwable throwable;
            private final MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>> callbacks;
            
            private InProgressRead() {
                this.callbacks = new MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>>();
            }
            
            public boolean hasNoWaiters() {
                return this.callbacks.isEmpty();
            }
            
            public boolean addToAsyncWaiters(final BiConsumer<CompoundTag, Throwable> callback) {
                return this.callbacks.add(callback);
            }
            
            public boolean cancel(final BiConsumer<CompoundTag, Throwable> callback) {
                return this.callbacks.remove(callback);
            }
            
            public void complete(final ChunkIOTask task, final CompoundTag value, final Throwable throwable) {
                this.value = value;
                this.throwable = throwable;
                BiConsumer<CompoundTag, Throwable> consumer;
                while ((consumer = this.callbacks.pollOrBlockAdds()) != null) {
                    try {
                        consumer.accept((value == null) ? null : value.copy(), throwable);
                    }
                    catch (final Throwable thr) {
                        InProgressRead.LOGGER.error("Callback " + ConcurrentUtil.genericToString(consumer) + " failed to handle chunk data (read) for task " + task.toString(), thr);
                    }
                }
            }
            
            static {
                LOGGER = LoggerFactory.getLogger(InProgressRead.class);
            }
        }
        
        private static final class InProgressWrite
        {
            private static final Logger LOGGER;
            private CompoundTag value;
            private Throwable throwable;
            private volatile boolean complete;
            private final MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>> callbacks;
            private final PrioritisedExecutor.PrioritisedTask writeTask;
            
            public InProgressWrite(final PrioritisedExecutor.PrioritisedTask writeTask) {
                this.callbacks = new MultiThreadedQueue<BiConsumer<CompoundTag, Throwable>>();
                this.writeTask = writeTask;
            }
            
            public boolean isComplete() {
                return this.complete;
            }
            
            public void schedule(final ChunkIOTask task, final Consumer<BiConsumer<CompoundTag, Throwable>> scheduler) {
                scheduler.accept((data, throwable) -> this.complete(task, data, throwable));
            }
            
            public boolean addToAsyncWaiters(final BiConsumer<CompoundTag, Throwable> callback) {
                return this.callbacks.add(callback);
            }
            
            public void addToWaiters(final ChunkIOTask task, final BiConsumer<CompoundTag, Throwable> consumer) {
                if (!this.callbacks.add(consumer)) {
                    this.syncAccept(task, consumer, this.value, this.throwable);
                }
            }
            
            private void syncAccept(final ChunkIOTask task, final BiConsumer<CompoundTag, Throwable> consumer, final CompoundTag value, final Throwable throwable) {
                try {
                    consumer.accept((value == null) ? null : value.copy(), throwable);
                }
                catch (final Throwable thr) {
                    InProgressWrite.LOGGER.error("Callback " + ConcurrentUtil.genericToString(consumer) + " failed to handle chunk data (write) for task " + task.toString(), thr);
                }
            }
            
            public void complete(final ChunkIOTask task, final CompoundTag value, final Throwable throwable) {
                this.value = value;
                this.throwable = throwable;
                this.complete = true;
                task.pendingWriteComplete(this);
                BiConsumer<CompoundTag, Throwable> consumer;
                while ((consumer = this.callbacks.pollOrBlockAdds()) != null) {
                    this.syncAccept(task, consumer, value, throwable);
                }
            }
            
            public boolean cancel(final BiConsumer<CompoundTag, Throwable> callback) {
                return this.callbacks.remove(callback);
            }
            
            static {
                LOGGER = LoggerFactory.getLogger(InProgressWrite.class);
            }
        }
    }
    
    public abstract static class RegionDataController
    {
        public final RegionFileType type;
        private final PrioritisedExecutor compressionExecutor;
        private final ConcurrentLong2ReferenceChainedHashTable<ChunkIOTask> chunkTasks;
        private final AreaDependentQueue regionIoQueue;
        private final AtomicLong inProgressTasks;
        
        public RegionDataController(final RegionFileType type, final PrioritisedExecutor ioExecutor, final PrioritisedExecutor compressionExecutor) {
            this.chunkTasks = new ConcurrentLong2ReferenceChainedHashTable<ChunkIOTask>();
            this.inProgressTasks = new AtomicLong();
            this.type = type;
            this.compressionExecutor = compressionExecutor;
            this.regionIoQueue = new AreaDependentQueue(ioExecutor, 5);
        }
        
        public PrioritisedExecutor.PrioritisedTask createRegionIoTask(final int chunkX, final int chunkZ, final Runnable run, final Priority priority) {
            return this.regionIoQueue.createTask(chunkX >> 5, chunkZ >> 5, 0, run, priority);
        }
        
        final void startTask(final ChunkIOTask task) {
            this.inProgressTasks.getAndIncrement();
        }
        
        final void endTask(final ChunkIOTask task) {
            this.inProgressTasks.getAndDecrement();
        }
        
        public boolean hasTasks() {
            return this.inProgressTasks.get() != 0L;
        }
        
        public long getTotalWorkingTasks() {
            return this.inProgressTasks.get();
        }
        
        public abstract RegionFileStorage getCache();
        
        public abstract WriteData startWrite(final int p0, final int p1, final CompoundTag p2) throws IOException;
        
        public abstract void finishWrite(final int p0, final int p1, final WriteData p2) throws IOException;
        
        public abstract ReadData readData(final int p0, final int p1) throws IOException;
        
        public abstract CompoundTag finishRead(final int p0, final int p1, final ReadData p2) throws IOException;
        
        record WriteData(CompoundTag input, WriteResult result, DataOutputStream output, IORunnable write) {
            public enum WriteResult
            {
                WRITE, 
                DELETE;
            }
        }
        
        record ReadData(ReadResult result, DataInputStream input, CompoundTag syncRead, int recalculateCount) {
            public enum ReadResult
            {
                NO_DATA, 
                HAS_DATA, 
                SYNC_READ;
            }
        }
        
        public interface IORunnable
        {
            void run(final RegionFile p0) throws IOException;
        }
    }
}
