// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.executor.queue;

import ca.spottedleaf.concurrentutil.util.IntPairUtil;
import java.util.List;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import java.util.concurrent.atomic.AtomicLong;

public final class AreaDependentQueue
{
    public static final long FLAG_ORDER_BY_STREAM = 1L;
    private final AtomicLong idGenerator;
    private final PrioritisedExecutor executor;
    private final ConcurrentLong2ReferenceChainedHashTable<AreaDependentQueue.Position> tasks;
    private final ReentrantAreaLock lock;
    private final boolean orderByLowerStream;
    
    public AreaDependentQueue(final PrioritisedExecutor executor, final int lockShift) {
        this(executor, lockShift, 0L);
    }
    
    public AreaDependentQueue(final PrioritisedExecutor executor, final int lockShift, final long flags) {
        this.idGenerator = new AtomicLong();
        this.tasks = ConcurrentLong2ReferenceChainedHashTable.createWithCapacity(1024, 0.25f);
        this.executor = executor;
        this.lock = new ReentrantAreaLock(lockShift);
        this.orderByLowerStream = ((flags & 0x1L) != 0x0L);
    }
    
    public long generateNextSubOrder() {
        return this.executor.generateNextSubOrder();
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int x, final int y, final int radius, final Runnable run) {
        return this.createTask(x - radius, y - radius, x + radius, y + radius, run);
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int x, final int y, final int radius, final Runnable run, final Priority priority) {
        return this.createTask(x - radius, y - radius, x + radius, y + radius, run, priority);
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int x, final int y, final int radius, final Runnable run, final Priority priority, final long subOrder, final long stream) {
        return this.createTask(x - radius, y - radius, x + radius, y + radius, run, priority, subOrder, stream);
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run) {
        return this.createTask(minX, minY, maxX, maxY, run, Priority.NORMAL);
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run, final Priority priority) {
        return this.createTask(minX, minY, maxX, maxY, run, priority, this.generateNextSubOrder(), 0L);
    }
    
    public PrioritisedExecutor.PrioritisedTask createTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run, final Priority priority, final long subOrder, final long stream) {
        if (minX > maxX || minY > maxY) {
            throw new IllegalArgumentException("min should be <= max");
        }
        return (PrioritisedExecutor.PrioritisedTask)new AreaDependentQueue.PositionedTask(this, this.idGenerator.getAndIncrement(), minX, minY, maxX, maxY, run, priority, subOrder, stream);
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int x, final int y, final int radius, final Runnable run) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(x, y, radius, run);
        ret.queue();
        return ret;
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int x, final int y, final int radius, final Runnable run, final Priority priority) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(x, y, radius, run, priority);
        ret.queue();
        return ret;
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int x, final int y, final int radius, final Runnable run, final Priority priority, final long subOrder, final long stream) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(x, y, radius, run, priority, subOrder, stream);
        ret.queue();
        return ret;
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(minX, minY, maxX, maxY, run);
        ret.queue();
        return ret;
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run, final Priority priority) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(minX, minY, maxX, maxY, run, priority);
        ret.queue();
        return ret;
    }
    
    public PrioritisedExecutor.PrioritisedTask queueTask(final int minX, final int minY, final int maxX, final int maxY, final Runnable run, final Priority priority, final long subOrder, final long stream) {
        final PrioritisedExecutor.PrioritisedTask ret = this.createTask(minX, minY, maxX, maxY, run, priority, subOrder, stream);
        ret.queue();
        return ret;
    }
    
    boolean add(final AreaDependentQueue.PositionedTask positionedTask, final AreaDependentQueue.QueuedTask task, final List<PrioritisedExecutor.PrioritisedTask> toCancel) {
        final int minX = positionedTask.minX;
        final int minY = positionedTask.minY;
        final int maxX = positionedTask.maxX;
        final int maxY = positionedTask.maxY;
        boolean first = true;
        for (int currY = minY; currY <= maxY; ++currY) {
            for (int currX = minX; currX <= maxX; ++currX) {
                final long key = IntPairUtil.key(currX, currY);
                final AreaDependentQueue.Position position = this.tasks.computeIfAbsent(key, keyInMap -> new AreaDependentQueue.Position());
                first &= position.addTask(task, (List)toCancel);
            }
        }
        return first;
    }
    
    void remove(final AreaDependentQueue.PositionedTask positionedTask, final AreaDependentQueue.QueuedTask task, final List<PrioritisedExecutor.PrioritisedTask> toQueue) {
        final int minX = positionedTask.minX;
        final int minY = positionedTask.minY;
        final int maxX = positionedTask.maxX;
        for (int maxY = positionedTask.maxY, currY = minY; currY <= maxY; ++currY) {
            for (int currX = minX; currX <= maxX; ++currX) {
                final long key = IntPairUtil.key(currX, currY);
                final AreaDependentQueue.Position position = this.tasks.get(key);
                if (!position.removeTask(task, (List)toQueue)) {
                    this.tasks.remove(key);
                }
            }
        }
    }
    
    void adjust(final AreaDependentQueue.PositionedTask positionedTask, final AreaDependentQueue.QueuedTask oldTask, final AreaDependentQueue.QueuedTask newTask, final List<PrioritisedExecutor.PrioritisedTask> toQueue, final List<PrioritisedExecutor.PrioritisedTask> toCancel) {
        final int minX = positionedTask.minX;
        final int minY = positionedTask.minY;
        final int maxX = positionedTask.maxX;
        for (int maxY = positionedTask.maxY, currY = minY; currY <= maxY; ++currY) {
            for (int currX = minX; currX <= maxX; ++currX) {
                this.tasks.get(IntPairUtil.key(currX, currY)).adjustTask(oldTask, newTask, (List)toQueue, (List)toCancel);
            }
        }
    }
}
