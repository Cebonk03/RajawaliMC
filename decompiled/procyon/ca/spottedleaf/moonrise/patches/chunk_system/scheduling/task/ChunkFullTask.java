// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import org.slf4j.LoggerFactory;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.lang.invoke.VarHandle;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import net.minecraft.world.level.chunk.ChunkAccess;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import org.slf4j.Logger;

public final class ChunkFullTask extends ChunkProgressionTask implements Runnable
{
    private static final Logger LOGGER;
    private final NewChunkHolder chunkHolder;
    private final ChunkAccess fromChunk;
    private final PrioritisedExecutor.PrioritisedTask convertToFullTask;
    protected volatile boolean scheduled;
    protected static final VarHandle SCHEDULED_HANDLE;
    
    public ChunkFullTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final NewChunkHolder chunkHolder, final ChunkAccess fromChunk, final Priority priority) {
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
        final PlatformHooks platformHooks = PlatformHooks.get();
        LevelChunk chunk;
        try {
            final PoiChunk poiChunk = this.chunkHolder.getPoiChunk();
            if (poiChunk == null) {
                ChunkFullTask.LOGGER.error("Expected poi chunk to be loaded with chunk for task " + this.toString());
            }
            else {
                poiChunk.load();
                super.world.getPoiManager().moonrise$checkConsistency(this.fromChunk);
            }
            final ChunkAccess fromChunk = this.fromChunk;
            if (fromChunk instanceof final ImposterProtoChunk wrappedFull) {
                chunk = wrappedFull.getWrapped();
            }
            else {
                final ServerLevel world = super.world;
                final ProtoChunk protoChunk = (ProtoChunk)this.fromChunk;
                chunk = new LevelChunk(super.world, protoChunk, unused -> PlatformHooks.get().postLoadProtoChunk(world, protoChunk));
                this.chunkHolder.replaceProtoChunk(new ImposterProtoChunk(chunk, false));
            }
            chunk.moonrise$setChunkHolder(this.chunkHolder);
            final NewChunkHolder chunkHolder = this.chunkHolder;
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
            }
            finally {
                platformHooks.setCurrentlyLoading(this.chunkHolder.vanillaChunkHolder, null);
            }
        }
        catch (final Throwable throwable) {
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
        if (ChunkFullTask.SCHEDULED_HANDLE.getAndSet(this, true)) {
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
    public void lowerPriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        this.convertToFullTask.lowerPriority(priority);
    }
    
    @Override
    public void setPriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        this.convertToFullTask.setPriority(priority);
    }
    
    @Override
    public void raisePriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        this.convertToFullTask.raisePriority(priority);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(ChunkFullTask.class);
        SCHEDULED_HANDLE = ConcurrentUtil.getVarHandle(ChunkFullTask.class, "scheduled", Boolean.TYPE);
    }
}
