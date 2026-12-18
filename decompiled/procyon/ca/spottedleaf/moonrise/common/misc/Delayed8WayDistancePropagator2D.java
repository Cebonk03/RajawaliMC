// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.misc;

import it.unimi.dsi.fastutil.bytes.ByteArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.LongIterator;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;

public final class Delayed8WayDistancePropagator2D
{
    protected final LevelMap levels;
    protected final Long2ByteOpenHashMap sources;
    protected final LongLinkedOpenHashSet updatedSources;
    protected final LevelChangeCallback changeCallback;
    protected final WorkQueue[] levelIncreaseWorkQueues;
    protected final WorkQueue[] levelRemoveWorkQueues;
    protected long levelIncreaseWorkQueueBitset;
    protected long levelRemoveWorkQueueBitset;
    
    public Delayed8WayDistancePropagator2D() {
        this(null);
    }
    
    public Delayed8WayDistancePropagator2D(final LevelChangeCallback changeCallback) {
        this.levels = new LevelMap(16384, 0.6f);
        this.sources = new Long2ByteOpenHashMap(4096, 0.6f);
        this.updatedSources = new LongLinkedOpenHashSet();
        this.levelIncreaseWorkQueues = new WorkQueue[64];
        for (int i = 0; i < this.levelIncreaseWorkQueues.length; ++i) {
            this.levelIncreaseWorkQueues[i] = new WorkQueue();
        }
        this.levelRemoveWorkQueues = new WorkQueue[64];
        for (int i = 0; i < this.levelRemoveWorkQueues.length; ++i) {
            this.levelRemoveWorkQueues[i] = new WorkQueue();
        }
        this.changeCallback = changeCallback;
    }
    
    public int getLevel(final long pos) {
        return this.levels.get(pos);
    }
    
    public int getLevel(final int x, final int z) {
        return this.levels.get(CoordinateUtils.getChunkKey(x, z));
    }
    
    public void setSource(final int x, final int z, final int level) {
        this.setSource(CoordinateUtils.getChunkKey(x, z), level);
    }
    
    public void setSource(final long coordinate, final int level) {
        if ((level & 0x3F) != level || level == 0) {
            throw new IllegalArgumentException("Level must be in (0, 63], not " + level);
        }
        final byte byteLevel = (byte)level;
        final byte oldLevel = this.sources.put(coordinate, byteLevel);
        if (oldLevel == byteLevel) {
            return;
        }
        this.updatedSources.add(coordinate);
    }
    
    public void removeSource(final int x, final int z) {
        this.removeSource(CoordinateUtils.getChunkKey(x, z));
    }
    
    public void removeSource(final long coordinate) {
        if (this.sources.remove(coordinate) != 0) {
            this.updatedSources.add(coordinate);
        }
    }
    
    protected final void addToIncreaseWorkQueue(final long coordinate, final byte level) {
        final WorkQueue queue = this.levelIncreaseWorkQueues[level];
        queue.queuedCoordinates.enqueue(coordinate);
        queue.queuedLevels.enqueue(level);
        this.levelIncreaseWorkQueueBitset |= 1L << level;
    }
    
    protected final void addToIncreaseWorkQueue(final long coordinate, final byte index, final byte level) {
        final WorkQueue queue = this.levelIncreaseWorkQueues[index];
        queue.queuedCoordinates.enqueue(coordinate);
        queue.queuedLevels.enqueue(level);
        this.levelIncreaseWorkQueueBitset |= 1L << index;
    }
    
    protected final void addToRemoveWorkQueue(final long coordinate, final byte level) {
        final WorkQueue queue = this.levelRemoveWorkQueues[level];
        queue.queuedCoordinates.enqueue(coordinate);
        queue.queuedLevels.enqueue(level);
        this.levelRemoveWorkQueueBitset |= 1L << level;
    }
    
    public boolean propagateUpdates() {
        if (this.updatedSources.isEmpty()) {
            return false;
        }
        boolean ret = false;
        final LongIterator iterator = this.updatedSources.iterator();
        while (iterator.hasNext()) {
            final long coordinate = iterator.nextLong();
            final byte currentLevel = this.levels.get(coordinate);
            final byte updatedSource = this.sources.get(coordinate);
            if (currentLevel == updatedSource) {
                continue;
            }
            ret = true;
            if (updatedSource > currentLevel) {
                this.addToIncreaseWorkQueue(coordinate, updatedSource);
            }
            else {
                this.addToRemoveWorkQueue(coordinate, currentLevel);
            }
        }
        this.updatedSources.clear();
        this.propagateIncreases();
        this.propagateDecreases();
        return ret;
    }
    
    protected void propagateIncreases() {
        int queueIndex = 0x3F ^ Long.numberOfLeadingZeros(this.levelIncreaseWorkQueueBitset);
        while (this.levelIncreaseWorkQueueBitset != 0L) {
            final WorkQueue queue = this.levelIncreaseWorkQueues[queueIndex];
            while (!queue.queuedLevels.isEmpty()) {
                final long coordinate = queue.queuedCoordinates.removeFirstLong();
                byte level = queue.queuedLevels.removeFirstByte();
                final boolean neighbourCheck = level < 0;
                byte currentLevel;
                if (neighbourCheck) {
                    level = (byte)(-level);
                    currentLevel = this.levels.get(coordinate);
                }
                else {
                    currentLevel = this.levels.putIfGreater(coordinate, level);
                }
                if (neighbourCheck) {
                    if (currentLevel != level) {
                        continue;
                    }
                }
                else if (currentLevel >= level) {
                    continue;
                }
                if (this.changeCallback != null) {
                    this.changeCallback.onLevelUpdate(coordinate, currentLevel, level);
                }
                if (level == 1) {
                    continue;
                }
                final byte neighbourLevel = (byte)(level - 1);
                final int x = (int)coordinate;
                final int z = (int)(coordinate >>> 32);
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        if ((dx | dz) != 0x0) {
                            final long neighbourCoordinate = CoordinateUtils.getChunkKey(x + dx, z + dz);
                            this.addToIncreaseWorkQueue(neighbourCoordinate, neighbourLevel);
                        }
                    }
                }
            }
            this.levelIncreaseWorkQueueBitset ^= 1L << queueIndex;
            queueIndex = (0x3F ^ Long.numberOfLeadingZeros(this.levelIncreaseWorkQueueBitset));
        }
    }
    
    protected void propagateDecreases() {
        int queueIndex = 0x3F ^ Long.numberOfLeadingZeros(this.levelRemoveWorkQueueBitset);
        while (this.levelRemoveWorkQueueBitset != 0L) {
            final WorkQueue queue = this.levelRemoveWorkQueues[queueIndex];
            while (!queue.queuedLevels.isEmpty()) {
                final long coordinate = queue.queuedCoordinates.removeFirstLong();
                final byte level = queue.queuedLevels.removeFirstByte();
                final byte currentLevel = this.levels.removeIfGreaterOrEqual(coordinate, level);
                if (currentLevel == 0) {
                    continue;
                }
                if (currentLevel > level) {
                    this.addToIncreaseWorkQueue(coordinate, currentLevel, (byte)(-currentLevel));
                }
                else {
                    if (this.changeCallback != null) {
                        this.changeCallback.onLevelUpdate(coordinate, currentLevel, (byte)0);
                    }
                    final byte source = this.sources.get(coordinate);
                    if (source != 0) {
                        this.addToIncreaseWorkQueue(coordinate, source);
                    }
                    if (level == 0) {
                        continue;
                    }
                    final byte neighbourLevel = (byte)(level - 1);
                    final int x = (int)coordinate;
                    final int z = (int)(coordinate >>> 32);
                    for (int dx = -1; dx <= 1; ++dx) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            if ((dx | dz) != 0x0) {
                                final long neighbourCoordinate = CoordinateUtils.getChunkKey(x + dx, z + dz);
                                this.addToRemoveWorkQueue(neighbourCoordinate, neighbourLevel);
                            }
                        }
                    }
                }
            }
            this.levelRemoveWorkQueueBitset ^= 1L << queueIndex;
            queueIndex = (0x3F ^ Long.numberOfLeadingZeros(this.levelRemoveWorkQueueBitset));
        }
        this.propagateIncreases();
    }
    
    protected static final class LevelMap extends Long2ByteOpenHashMap
    {
        public LevelMap() {
        }
        
        public LevelMap(final int expected, final float loadFactor) {
            super(expected, loadFactor);
        }
        
        private int find(final long k) {
            if (k == 0L) {
                return this.containsNullKey ? this.n : (-(this.n + 1));
            }
            final long[] key = this.key;
            int pos;
            long curr;
            if ((curr = key[pos = ((int)HashCommon.mix(k) & this.mask)]) == 0L) {
                return -(pos + 1);
            }
            if (k == curr) {
                return pos;
            }
            while ((curr = key[pos = (pos + 1 & this.mask)]) != 0L) {
                if (k == curr) {
                    return pos;
                }
            }
            return -(pos + 1);
        }
        
        private void insert(final int pos, final long k, final byte v) {
            if (pos == this.n) {
                this.containsNullKey = true;
            }
            this.key[pos] = k;
            this.value[pos] = v;
            if (this.size++ >= this.maxFill) {
                this.rehash(HashCommon.arraySize(this.size + 1, this.f));
            }
        }
        
        public byte putIfGreater(final long key, final byte value) {
            final int pos = this.find(key);
            if (pos < 0) {
                if (this.defRetValue < value) {
                    this.insert(-pos - 1, key, value);
                }
                return this.defRetValue;
            }
            final byte curr = this.value[pos];
            if (value > curr) {
                this.value[pos] = value;
                return curr;
            }
            return curr;
        }
        
        private void removeEntry(final int pos) {
            --this.size;
            this.shiftKeys(pos);
            if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
                this.rehash(this.n / 2);
            }
        }
        
        private void removeNullEntry() {
            this.containsNullKey = false;
            --this.size;
            if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
                this.rehash(this.n / 2);
            }
        }
        
        public byte removeIfGreaterOrEqual(final long key, final byte value) {
            if (key == 0L) {
                if (!this.containsNullKey) {
                    return this.defRetValue;
                }
                final byte current = this.value[this.n];
                if (value >= current) {
                    this.removeNullEntry();
                    return current;
                }
                return current;
            }
            else {
                final long[] keys = this.key;
                final byte[] values = this.value;
                int pos;
                long curr;
                if ((curr = keys[pos = ((int)HashCommon.mix(key) & this.mask)]) == 0L) {
                    return this.defRetValue;
                }
                if (key != curr) {
                    while ((curr = keys[pos = (pos + 1 & this.mask)]) != 0L) {
                        if (key == curr) {
                            final byte current2 = values[pos];
                            if (value >= current2) {
                                this.removeEntry(pos);
                                return current2;
                            }
                            return current2;
                        }
                    }
                    return this.defRetValue;
                }
                final byte current2 = values[pos];
                if (value >= current2) {
                    this.removeEntry(pos);
                    return current2;
                }
                return current2;
            }
        }
    }
    
    protected static final class WorkQueue
    {
        public final NoResizeLongArrayFIFODeque queuedCoordinates;
        public final NoResizeByteArrayFIFODeque queuedLevels;
        
        protected WorkQueue() {
            this.queuedCoordinates = new NoResizeLongArrayFIFODeque();
            this.queuedLevels = new NoResizeByteArrayFIFODeque();
        }
    }
    
    protected static final class NoResizeLongArrayFIFODeque extends LongArrayFIFOQueue
    {
        public long removeFirstLong() {
            final long t = this.array[this.start];
            if (++this.start == this.length) {
                this.start = 0;
            }
            return t;
        }
    }
    
    protected static final class NoResizeByteArrayFIFODeque extends ByteArrayFIFOQueue
    {
        public byte removeFirstByte() {
            final byte t = this.array[this.start];
            if (++this.start == this.length) {
                this.start = 0;
            }
            return t;
        }
    }
    
    @FunctionalInterface
    public interface LevelChangeCallback
    {
        void onLevelUpdate(final long p0, final byte p1, final byte p2);
    }
}
