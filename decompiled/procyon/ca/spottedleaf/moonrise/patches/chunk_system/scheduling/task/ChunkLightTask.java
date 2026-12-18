// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.level.chunk.ProtoChunk;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface;
import java.util.function.BooleanSupplier;
import net.minecraft.world.level.ChunkPos;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.PriorityHolder;
import org.apache.logging.log4j.LogManager;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.apache.logging.log4j.Logger;

public final class ChunkLightTask extends ChunkProgressionTask
{
    private static final Logger LOGGER;
    private final ChunkAccess fromChunk;
    private final LightTaskPriorityHolder priorityHolder;
    
    public ChunkLightTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ, final ChunkAccess chunk, final Priority priority) {
        super(scheduler, world, chunkX, chunkZ);
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        this.priorityHolder = new LightTaskPriorityHolder(priority, this);
        this.fromChunk = chunk;
    }
    
    @Override
    public boolean isScheduled() {
        return this.priorityHolder.isScheduled();
    }
    
    @Override
    public ChunkStatus getTargetStatus() {
        return ChunkStatus.LIGHT;
    }
    
    @Override
    public void schedule() {
        this.priorityHolder.schedule();
    }
    
    @Override
    public void cancel() {
        this.priorityHolder.cancel();
    }
    
    @Override
    public Priority getPriority() {
        return this.priorityHolder.getPriority();
    }
    
    @Override
    public void lowerPriority(final Priority priority) {
        this.priorityHolder.raisePriority(priority);
    }
    
    @Override
    public void setPriority(final Priority priority) {
        this.priorityHolder.setPriority(priority);
    }
    
    @Override
    public void raisePriority(final Priority priority) {
        this.priorityHolder.raisePriority(priority);
    }
    
    static {
        LOGGER = LogManager.getLogger();
    }
    
    private static final class LightTaskPriorityHolder extends PriorityHolder
    {
        private final ChunkLightTask task;
        
        private LightTaskPriorityHolder(final Priority priority, final ChunkLightTask task) {
            super(priority);
            this.task = task;
        }
        
        @Override
        protected void cancelScheduled() {
            final ChunkLightTask task = this.task;
            task.complete(null, null);
        }
        
        @Override
        protected Priority getScheduledPriority() {
            final ChunkLightTask task = this.task;
            return task.world.getChunkSource().getLightEngine().starlight$getLightEngine().getServerLightQueue().getPriority(task.chunkX, task.chunkZ);
        }
        
        @Override
        protected void scheduleTask(final Priority priority) {
            final ChunkLightTask task = this.task;
            final StarLightInterface starLightInterface = task.world.getChunkSource().getLightEngine().starlight$getLightEngine();
            final StarLightInterface.ServerLightQueue lightQueue = starLightInterface.getServerLightQueue();
            lightQueue.queueChunkLightTask(new ChunkPos(task.chunkX, task.chunkZ), new LightTask(starLightInterface, task), priority);
            lightQueue.setPriority(task.chunkX, task.chunkZ, priority);
        }
        
        @Override
        protected void lowerPriorityScheduled(final Priority priority) {
            final ChunkLightTask task = this.task;
            final StarLightInterface starLightInterface = task.world.getChunkSource().getLightEngine().starlight$getLightEngine();
            final StarLightInterface.ServerLightQueue lightQueue = starLightInterface.getServerLightQueue();
            lightQueue.lowerPriority(task.chunkX, task.chunkZ, priority);
        }
        
        @Override
        protected void setPriorityScheduled(final Priority priority) {
            final ChunkLightTask task = this.task;
            final StarLightInterface starLightInterface = task.world.getChunkSource().getLightEngine().starlight$getLightEngine();
            final StarLightInterface.ServerLightQueue lightQueue = starLightInterface.getServerLightQueue();
            lightQueue.setPriority(task.chunkX, task.chunkZ, priority);
        }
        
        @Override
        protected void raisePriorityScheduled(final Priority priority) {
            final ChunkLightTask task = this.task;
            final StarLightInterface starLightInterface = task.world.getChunkSource().getLightEngine().starlight$getLightEngine();
            final StarLightInterface.ServerLightQueue lightQueue = starLightInterface.getServerLightQueue();
            lightQueue.raisePriority(task.chunkX, task.chunkZ, priority);
        }
    }
    
    private static final class LightTask implements BooleanSupplier
    {
        private final StarLightInterface lightEngine;
        private final ChunkLightTask task;
        
        public LightTask(final StarLightInterface lightEngine, final ChunkLightTask task) {
            this.lightEngine = lightEngine;
            this.task = task;
        }
        
        @Override
        public boolean getAsBoolean() {
            final ChunkLightTask task = this.task;
            if (!task.priorityHolder.markExecuting()) {
                return false;
            }
            try {
                final Boolean[] emptySections = StarLightEngine.getEmptySectionsForChunk(task.fromChunk);
                if (task.fromChunk.isLightCorrect() && task.fromChunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
                    this.lightEngine.forceLoadInChunk(task.fromChunk, emptySections);
                    this.lightEngine.checkChunkEdges(task.chunkX, task.chunkZ);
                }
                else {
                    task.fromChunk.setLightCorrect(false);
                    this.lightEngine.lightChunk(task.fromChunk, emptySections);
                    task.fromChunk.setLightCorrect(true);
                }
                final ChunkAccess fromChunk = task.fromChunk;
                if (fromChunk instanceof final ProtoChunk chunk) {
                    if (chunk.getPersistedStatus() == ChunkStatus.LIGHT.getParent()) {
                        chunk.setPersistedStatus(ChunkStatus.LIGHT);
                    }
                }
            }
            catch (final Throwable thr) {
                ChunkLightTask.LOGGER.fatal("Failed to light chunk " + task.fromChunk.getPos().toString() + " in world '" + WorldUtil.getWorldName(this.lightEngine.getWorld()), thr);
                task.complete(null, thr);
                return true;
            }
            task.complete(task.fromChunk, null);
            return true;
        }
    }
}
