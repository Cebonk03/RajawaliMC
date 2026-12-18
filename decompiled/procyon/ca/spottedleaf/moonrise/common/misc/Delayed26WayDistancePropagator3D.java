// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.misc;

import it.unimi.dsi.fastutil.longs.LongIterator;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;

public final class Delayed26WayDistancePropagator3D
{
    protected final Delayed8WayDistancePropagator2D.LevelMap levels;
    protected final Long2ByteOpenHashMap sources;
    protected final LongLinkedOpenHashSet updatedSources;
    protected final LevelChangeCallback changeCallback;
    protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelIncreaseWorkQueues;
    protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelRemoveWorkQueues;
    protected long levelIncreaseWorkQueueBitset;
    protected long levelRemoveWorkQueueBitset;
    
    public Delayed26WayDistancePropagator3D() {
        this(null);
    }
    
    public Delayed26WayDistancePropagator3D(final LevelChangeCallback changeCallback) {
        this.levels = new Delayed8WayDistancePropagator2D.LevelMap(16384, 0.6f);
        this.sources = new Long2ByteOpenHashMap(4096, 0.6f);
        this.updatedSources = new LongLinkedOpenHashSet();
        this.levelIncreaseWorkQueues = new Delayed8WayDistancePropagator2D.WorkQueue[64];
        for (int i = 0; i < this.levelIncreaseWorkQueues.length; ++i) {
            this.levelIncreaseWorkQueues[i] = new Delayed8WayDistancePropagator2D.WorkQueue();
        }
        this.levelRemoveWorkQueues = new Delayed8WayDistancePropagator2D.WorkQueue[64];
        for (int i = 0; i < this.levelRemoveWorkQueues.length; ++i) {
            this.levelRemoveWorkQueues[i] = new Delayed8WayDistancePropagator2D.WorkQueue();
        }
        this.changeCallback = changeCallback;
    }
    
    public int getLevel(final long pos) {
        return this.levels.get(pos);
    }
    
    public int getLevel(final int x, final int y, final int z) {
        return this.levels.get(CoordinateUtils.getChunkSectionKey(x, y, z));
    }
    
    public void setSource(final int x, final int y, final int z, final int level) {
        this.setSource(CoordinateUtils.getChunkSectionKey(x, y, z), level);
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
    
    public void removeSource(final int x, final int y, final int z) {
        this.removeSource(CoordinateUtils.getChunkSectionKey(x, y, z));
    }
    
    public void removeSource(final long coordinate) {
        if (this.sources.remove(coordinate) != 0) {
            this.updatedSources.add(coordinate);
        }
    }
    
    protected final void addToIncreaseWorkQueue(final long coordinate, final byte level) {
        final Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[level];
        queue.queuedCoordinates.enqueue(coordinate);
        queue.queuedLevels.enqueue(level);
        this.levelIncreaseWorkQueueBitset |= 1L << level;
    }
    
    protected final void addToIncreaseWorkQueue(final long coordinate, final byte index, final byte level) {
        final Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[index];
        queue.queuedCoordinates.enqueue(coordinate);
        queue.queuedLevels.enqueue(level);
        this.levelIncreaseWorkQueueBitset |= 1L << index;
    }
    
    protected final void addToRemoveWorkQueue(final long coordinate, final byte level) {
        final Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelRemoveWorkQueues[level];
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
            final Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[queueIndex];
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
                final int x = CoordinateUtils.getChunkSectionX(coordinate);
                final int y = CoordinateUtils.getChunkSectionY(coordinate);
                final int z = CoordinateUtils.getChunkSectionZ(coordinate);
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        for (int dx = -1; dx <= 1; ++dx) {
                            if ((dy | dz | dx) != 0x0) {
                                final long neighbourCoordinate = CoordinateUtils.getChunkSectionKey(dx + x, dy + y, dz + z);
                                this.addToIncreaseWorkQueue(neighbourCoordinate, neighbourLevel);
                            }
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
            final Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelRemoveWorkQueues[queueIndex];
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
                    final int x = CoordinateUtils.getChunkSectionX(coordinate);
                    final int y = CoordinateUtils.getChunkSectionY(coordinate);
                    final int z = CoordinateUtils.getChunkSectionZ(coordinate);
                    for (int dy = -1; dy <= 1; ++dy) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            for (int dx = -1; dx <= 1; ++dx) {
                                if ((dy | dz | dx) != 0x0) {
                                    final long neighbourCoordinate = CoordinateUtils.getChunkSectionKey(dx + x, dy + y, dz + z);
                                    this.addToRemoveWorkQueue(neighbourCoordinate, neighbourLevel);
                                }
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
    
    @FunctionalInterface
    public interface LevelChangeCallback
    {
        void onLevelUpdate(final long p0, final byte p1, final byte p2);
    }
}
