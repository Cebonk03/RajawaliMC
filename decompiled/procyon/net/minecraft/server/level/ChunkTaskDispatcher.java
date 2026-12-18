// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.thread.StrictQueue;
import net.minecraft.SharedConstants;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.world.level.ChunkPos;
import java.util.concurrent.Executor;
import net.minecraft.util.thread.PriorityConsecutiveExecutor;
import net.minecraft.util.thread.TaskScheduler;
import org.slf4j.Logger;

public class ChunkTaskDispatcher implements ChunkHolder.LevelChangeListener, AutoCloseable
{
    public static final int DISPATCHER_PRIORITY_COUNT = 4;
    private static final Logger LOGGER;
    private final ChunkTaskPriorityQueue queue;
    private final TaskScheduler<Runnable> executor;
    private final PriorityConsecutiveExecutor dispatcher;
    protected boolean sleeping;
    
    public ChunkTaskDispatcher(final TaskScheduler<Runnable> executor, final Executor dispatcher) {
        this.queue = new ChunkTaskPriorityQueue(executor.name() + "_queue");
        this.executor = executor;
        this.dispatcher = new PriorityConsecutiveExecutor(4, dispatcher, "dispatcher");
        this.sleeping = true;
    }
    
    public boolean hasWork() {
        return this.dispatcher.hasWork() || this.queue.hasWork();
    }
    
    @Override
    public void onLevelChange(final ChunkPos chunkPos, final IntSupplier queueLevelGetter, final int ticketLevel, final IntConsumer queueLevelSetter) {
        this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(0, () -> {
            final int asInt = queueLevelGetter.getAsInt();
            if (SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
                ChunkTaskDispatcher.LOGGER.debug("RES {} {} -> {}", chunkPos, asInt, ticketLevel);
            }
            this.queue.resortChunkTasks(asInt, chunkPos, ticketLevel);
            queueLevelSetter.accept(ticketLevel);
        }));
    }
    
    public void release(final long chunkPos, final Runnable afterRelease, final boolean fullClear) {
        this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(1, () -> {
            this.queue.release(chunkPos, fullClear);
            this.onRelease(chunkPos);
            if (this.sleeping) {
                this.sleeping = false;
                this.pollTask();
            }
            afterRelease.run();
        }));
    }
    
    public void submit(final Runnable task, final long chunkPos, final IntSupplier queueLevelSupplier) {
        this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(2, () -> {
            final int asInt = queueLevelSupplier.getAsInt();
            if (SharedConstants.DEBUG_VERBOSE_SERVER_EVENTS) {
                ChunkTaskDispatcher.LOGGER.debug("SUB {} {} {} {}", new ChunkPos(chunkPos), asInt, this.executor, this.queue);
            }
            this.queue.submit(task, chunkPos, asInt);
            if (this.sleeping) {
                this.sleeping = false;
                this.pollTask();
            }
        }));
    }
    
    protected void pollTask() {
        this.dispatcher.schedule(new StrictQueue.RunnableWithPriority(3, () -> {
            final ChunkTaskPriorityQueue.TasksForChunk tasksForChunk = this.popTasks();
            if (tasksForChunk == null) {
                this.sleeping = true;
            }
            else {
                this.scheduleForExecution(tasksForChunk);
            }
        }));
    }
    
    protected void scheduleForExecution(final ChunkTaskPriorityQueue.TasksForChunk tasks) {
        CompletableFuture.allOf((CompletableFuture<?>[])tasks.tasks().stream().map(runnable -> this.executor.scheduleWithResult(completableFuture -> {
            runnable.run();
            completableFuture.complete(Unit.INSTANCE);
        })).toArray(CompletableFuture[]::new)).thenAccept(_void -> this.pollTask());
    }
    
    protected void onRelease(final long chunkPos) {
    }
    
    protected ChunkTaskPriorityQueue.TasksForChunk popTasks() {
        return this.queue.pop();
    }
    
    @Override
    public void close() {
        this.executor.close();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
