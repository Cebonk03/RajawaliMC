// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import java.util.Map;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import java.lang.invoke.VarHandle;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.BiConsumer;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;

public abstract class ChunkProgressionTask
{
    private final MultiThreadedQueue<BiConsumer<ChunkAccess, Throwable>> waiters;
    private ChunkAccess completedChunk;
    private Throwable completedThrowable;
    protected final ChunkTaskScheduler scheduler;
    protected final ServerLevel world;
    protected final int chunkX;
    protected final int chunkZ;
    protected volatile boolean completed;
    protected static final VarHandle COMPLETED_HANDLE;
    
    protected ChunkProgressionTask(final ChunkTaskScheduler scheduler, final ServerLevel world, final int chunkX, final int chunkZ) {
        this.waiters = new MultiThreadedQueue<BiConsumer<ChunkAccess, Throwable>>();
        this.scheduler = scheduler;
        this.world = world;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }
    
    public abstract boolean isScheduled();
    
    public abstract ChunkStatus getTargetStatus();
    
    public abstract void schedule();
    
    public abstract void cancel();
    
    public abstract Priority getPriority();
    
    public abstract void lowerPriority(final Priority p0);
    
    public abstract void setPriority(final Priority p0);
    
    public abstract void raisePriority(final Priority p0);
    
    public final void onComplete(final BiConsumer<ChunkAccess, Throwable> onComplete) {
        if (!this.waiters.add(onComplete)) {
            try {
                onComplete.accept(this.completedChunk, this.completedThrowable);
            }
            catch (final Throwable throwable) {
                this.scheduler.unrecoverableChunkSystemFailure(this.chunkX, this.chunkZ, Map.of("Consumer", ChunkTaskScheduler.stringIfNull(onComplete), "Completed throwable", ChunkTaskScheduler.stringIfNull(this.completedThrowable)), throwable);
            }
        }
    }
    
    protected final void complete(final ChunkAccess chunk, final Throwable throwable) {
        try {
            this.complete0(chunk, throwable);
        }
        catch (final Throwable thr2) {
            this.scheduler.unrecoverableChunkSystemFailure(this.chunkX, this.chunkZ, Map.of("Completed throwable", ChunkTaskScheduler.stringIfNull(throwable)), thr2);
        }
    }
    
    private void complete0(final ChunkAccess chunk, final Throwable throwable) {
        if (ChunkProgressionTask.COMPLETED_HANDLE.getAndSet(this, true)) {
            throw new IllegalStateException("Already completed");
        }
        this.completedChunk = chunk;
        this.completedThrowable = throwable;
        BiConsumer<ChunkAccess, Throwable> consumer;
        while ((consumer = this.waiters.pollOrBlockAdds()) != null) {
            consumer.accept(chunk, throwable);
        }
    }
    
    @Override
    public String toString() {
        return "ChunkProgressionTask{class: " + this.getClass().getName() + ", for world: " + WorldUtil.getWorldName(this.world) + ", chunk: (" + this.chunkX + "," + this.chunkZ + "), hashcode: " + System.identityHashCode(this) + ", priority: " + String.valueOf(this.getPriority()) + ", status: " + this.getTargetStatus().toString() + ", scheduled: " + this.isScheduled();
    }
    
    static {
        COMPLETED_HANDLE = ConcurrentUtil.getVarHandle(ChunkProgressionTask.class, "completed", Boolean.TYPE);
    }
}
