// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.function.LongPredicate;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;

public abstract class DynamicGraphMinFixedPoint
{
    public static final long SOURCE = Long.MAX_VALUE;
    private static final int NO_COMPUTED_LEVEL = 255;
    protected final int levelCount;
    private final LeveledPriorityQueue priorityQueue;
    private final Long2ByteMap computedLevels;
    private volatile boolean hasWork;
    
    protected DynamicGraphMinFixedPoint(final int firstQueuedLevel, final int width, final int height) {
        if (firstQueuedLevel >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        }
        this.levelCount = firstQueuedLevel;
        this.priorityQueue = new LeveledPriorityQueue(firstQueuedLevel, width);
        (this.computedLevels = new Long2ByteOpenHashMap(height, 0.5f) {
            @Override
            protected void rehash(final int newSize) {
                if (newSize > height) {
                    super.rehash(newSize);
                }
            }
        }).defaultReturnValue((byte)(-1));
    }
    
    protected void removeFromQueue(final long position) {
        final int i = this.computedLevels.remove(position) & 0xFF;
        if (i != 255) {
            final int level = this.getLevel(position);
            final int i2 = this.calculatePriority(level, i);
            this.priorityQueue.dequeue(position, i2, this.levelCount);
            this.hasWork = !this.priorityQueue.isEmpty();
        }
    }
    
    public void removeIf(final LongPredicate predicate) {
        final LongList list = new LongArrayList();
        this.computedLevels.keySet().forEach(value -> {
            if (predicate.test(value)) {
                list.add(value);
            }
        });
        list.forEach(this::removeFromQueue);
    }
    
    private int calculatePriority(final int oldLevel, final int newLevel) {
        return Math.min(Math.min(oldLevel, newLevel), this.levelCount - 1);
    }
    
    protected void checkNode(final long pos) {
        this.checkEdge(pos, pos, this.levelCount - 1, false);
    }
    
    protected void checkEdge(final long fromPos, final long toPos, final int newLevel, final boolean isDecreasing) {
        this.checkEdge(fromPos, toPos, newLevel, this.getLevel(toPos), this.computedLevels.get(toPos) & 0xFF, isDecreasing);
        this.hasWork = !this.priorityQueue.isEmpty();
    }
    
    private void checkEdge(final long fromPos, final long toPos, int newLevel, int previousLevel, int propagationLevel, final boolean isDecreasing) {
        if (!this.isSource(toPos)) {
            newLevel = Mth.clamp(newLevel, 0, this.levelCount - 1);
            previousLevel = Mth.clamp(previousLevel, 0, this.levelCount - 1);
            final boolean flag = propagationLevel == 255;
            if (flag) {
                propagationLevel = previousLevel;
            }
            int min;
            if (isDecreasing) {
                min = Math.min(propagationLevel, newLevel);
            }
            else {
                min = Mth.clamp(this.getComputedLevel(toPos, fromPos, newLevel), 0, this.levelCount - 1);
            }
            final int i = this.calculatePriority(previousLevel, propagationLevel);
            if (previousLevel != min) {
                final int i2 = this.calculatePriority(previousLevel, min);
                if (i != i2 && !flag) {
                    this.priorityQueue.dequeue(toPos, i, i2);
                }
                this.priorityQueue.enqueue(toPos, i2);
                this.computedLevels.put(toPos, (byte)min);
            }
            else if (!flag) {
                this.priorityQueue.dequeue(toPos, i, this.levelCount);
                this.computedLevels.remove(toPos);
            }
        }
    }
    
    protected final void checkNeighbor(final long fromPos, final long toPos, final int sourceLevel, final boolean isDecreasing) {
        final int i = this.computedLevels.get(toPos) & 0xFF;
        final int i2 = Mth.clamp(this.computeLevelFromNeighbor(fromPos, toPos, sourceLevel), 0, this.levelCount - 1);
        if (isDecreasing) {
            this.checkEdge(fromPos, toPos, i2, this.getLevel(toPos), i, isDecreasing);
        }
        else {
            final boolean flag = i == 255;
            int i3;
            if (flag) {
                i3 = Mth.clamp(this.getLevel(toPos), 0, this.levelCount - 1);
            }
            else {
                i3 = i;
            }
            if (i2 == i3) {
                this.checkEdge(fromPos, toPos, this.levelCount - 1, flag ? i3 : this.getLevel(toPos), i, isDecreasing);
            }
        }
    }
    
    protected final boolean hasWork() {
        return this.hasWork;
    }
    
    protected final int runUpdates(int toUpdateCount) {
        if (this.priorityQueue.isEmpty()) {
            return toUpdateCount;
        }
        while (!this.priorityQueue.isEmpty() && toUpdateCount > 0) {
            --toUpdateCount;
            final long l = this.priorityQueue.removeFirstLong();
            final int i = Mth.clamp(this.getLevel(l), 0, this.levelCount - 1);
            final int i2 = this.computedLevels.remove(l) & 0xFF;
            if (i2 < i) {
                this.setLevel(l, i2);
                this.checkNeighborsAfterUpdate(l, i2, true);
            }
            else {
                if (i2 <= i) {
                    continue;
                }
                this.setLevel(l, this.levelCount - 1);
                if (i2 != this.levelCount - 1) {
                    this.priorityQueue.enqueue(l, this.calculatePriority(this.levelCount - 1, i2));
                    this.computedLevels.put(l, (byte)i2);
                }
                this.checkNeighborsAfterUpdate(l, i, false);
            }
        }
        this.hasWork = !this.priorityQueue.isEmpty();
        return toUpdateCount;
    }
    
    public int getQueueSize() {
        return this.computedLevels.size();
    }
    
    protected boolean isSource(final long pos) {
        return pos == Long.MAX_VALUE;
    }
    
    protected abstract int getComputedLevel(final long p0, final long p1, final int p2);
    
    protected abstract void checkNeighborsAfterUpdate(final long p0, final int p1, final boolean p2);
    
    protected abstract int getLevel(final long p0);
    
    protected abstract void setLevel(final long p0, final int p1);
    
    protected abstract int computeLevelFromNeighbor(final long p0, final long p1, final int p2);
}
