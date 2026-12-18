// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.Iterator;
import java.util.Collection;
import com.google.common.collect.Lists;
import net.minecraft.world.level.ChunkPos;
import java.util.stream.IntStream;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.List;

public class ChunkTaskPriorityQueue
{
    public static final int PRIORITY_LEVEL_COUNT;
    private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> queuesPerPriority;
    private volatile int topPriorityQueueIndex;
    private final String name;
    
    public ChunkTaskPriorityQueue(final String name) {
        this.queuesPerPriority = IntStream.range(0, ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT).mapToObj(i -> new Long2ObjectLinkedOpenHashMap()).toList();
        this.topPriorityQueueIndex = ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT;
        this.name = name;
    }
    
    protected void resortChunkTasks(final int queueLevel, final ChunkPos chunkPos, final int ticketLevel) {
        if (queueLevel < ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT) {
            final Long2ObjectLinkedOpenHashMap<List<Runnable>> map = this.queuesPerPriority.get(queueLevel);
            final List<Runnable> list = map.remove(chunkPos.toLong());
            if (queueLevel == this.topPriorityQueueIndex) {
                while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
                    ++this.topPriorityQueueIndex;
                }
            }
            if (list != null && !list.isEmpty()) {
                ((List)this.queuesPerPriority.get(ticketLevel).computeIfAbsent(chunkPos.toLong(), chunkPos1 -> Lists.newArrayList())).addAll(list);
                this.topPriorityQueueIndex = Math.min(this.topPriorityQueueIndex, ticketLevel);
            }
        }
    }
    
    protected void submit(final Runnable task, final long chunkPos, final int queueLevel) {
        this.queuesPerPriority.get(queueLevel).computeIfAbsent(chunkPos, chunkPos1 -> Lists.newArrayList()).add(task);
        this.topPriorityQueueIndex = Math.min(this.topPriorityQueueIndex, queueLevel);
    }
    
    protected void release(final long chunkPos, final boolean fullClear) {
        for (final Long2ObjectLinkedOpenHashMap<List<Runnable>> map : this.queuesPerPriority) {
            final List<Runnable> list = map.get(chunkPos);
            if (list != null) {
                if (fullClear) {
                    list.clear();
                }
                if (!list.isEmpty()) {
                    continue;
                }
                map.remove(chunkPos);
            }
        }
        while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
            ++this.topPriorityQueueIndex;
        }
    }
    
    public TasksForChunk pop() {
        if (!this.hasWork()) {
            return null;
        }
        final int i = this.topPriorityQueueIndex;
        final Long2ObjectLinkedOpenHashMap<List<Runnable>> map = this.queuesPerPriority.get(i);
        final long l = map.firstLongKey();
        final List<Runnable> list = map.removeFirst();
        while (this.hasWork() && this.queuesPerPriority.get(this.topPriorityQueueIndex).isEmpty()) {
            ++this.topPriorityQueueIndex;
        }
        return new TasksForChunk(l, list);
    }
    
    public boolean hasWork() {
        return this.topPriorityQueueIndex < ChunkTaskPriorityQueue.PRIORITY_LEVEL_COUNT;
    }
    
    @Override
    public String toString() {
        return this.name + " " + this.topPriorityQueueIndex + "...";
    }
    
    static {
        PRIORITY_LEVEL_COUNT = ChunkLevel.MAX_LEVEL + 2;
    }
    
    record TasksForChunk(long chunkPos, List<Runnable> tasks) {}
}
