// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;

public class LeveledPriorityQueue
{
    private final int levelCount;
    private final LongLinkedOpenHashSet[] queues;
    private int firstQueuedLevel;
    
    public LeveledPriorityQueue(final int levelCount, final int expectedSize) {
        this.levelCount = levelCount;
        this.queues = new LongLinkedOpenHashSet[levelCount];
        for (int i = 0; i < levelCount; ++i) {
            this.queues[i] = new LongLinkedOpenHashSet(expectedSize, 0.5f) {
                @Override
                protected void rehash(final int firstQueuedLevel) {
                    if (firstQueuedLevel > expectedSize) {
                        super.rehash(firstQueuedLevel);
                    }
                }
            };
        }
        this.firstQueuedLevel = levelCount;
    }
    
    public long removeFirstLong() {
        final LongLinkedOpenHashSet set = this.queues[this.firstQueuedLevel];
        final long l = set.removeFirstLong();
        if (set.isEmpty()) {
            this.checkFirstQueuedLevel(this.levelCount);
        }
        return l;
    }
    
    public boolean isEmpty() {
        return this.firstQueuedLevel >= this.levelCount;
    }
    
    public void dequeue(final long value, final int levelIndex, final int endIndex) {
        final LongLinkedOpenHashSet set = this.queues[levelIndex];
        set.remove(value);
        if (set.isEmpty() && this.firstQueuedLevel == levelIndex) {
            this.checkFirstQueuedLevel(endIndex);
        }
    }
    
    public void enqueue(final long value, final int levelIndex) {
        this.queues[levelIndex].add(value);
        if (this.firstQueuedLevel > levelIndex) {
            this.firstQueuedLevel = levelIndex;
        }
    }
    
    private void checkFirstQueuedLevel(final int endLevelIndex) {
        final int i = this.firstQueuedLevel;
        this.firstQueuedLevel = endLevelIndex;
        for (int i2 = i + 1; i2 < endLevelIndex; ++i2) {
            if (!this.queues[i2].isEmpty()) {
                this.firstQueuedLevel = i2;
                break;
            }
        }
    }
}
