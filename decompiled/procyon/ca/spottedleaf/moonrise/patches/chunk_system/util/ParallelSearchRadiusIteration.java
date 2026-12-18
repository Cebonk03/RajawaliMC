// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.util;

import java.util.Arrays;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Objects;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public final class ParallelSearchRadiusIteration
{
    private static final long[][] SEARCH_RADIUS_ITERATION_LIST;
    
    public static long[] getSearchIteration(final int radius) {
        return ParallelSearchRadiusIteration.SEARCH_RADIUS_ITERATION_LIST[Math.min(ParallelSearchRadiusIteration.SEARCH_RADIUS_ITERATION_LIST.length - 1, radius)];
    }
    
    private static int getDistanceSize(final int radius, final int max) {
        if (radius == 0) {
            return 1;
        }
        final int diff = radius - max;
        if (diff <= 0) {
            return 4 * radius;
        }
        return 4 * (max - Math.max(0, diff - 1));
    }
    
    private static int getQ1DistanceSize(final int radius, final int max) {
        if (radius == 0) {
            return 1;
        }
        final int diff = radius - max;
        if (diff <= 0) {
            return radius + 1;
        }
        return max - diff + 1;
    }
    
    private static CustomLongArray[] makeQ1BFS(final int radius) {
        final CustomLongArray[] ret = new CustomLongArray[2 * radius + 1];
        final BasicFIFOLQueue queue = new BasicFIFOLQueue(Math.max(1, 4 * radius) + 1);
        final LongOpenHashSet seen = new LongOpenHashSet((radius + 1) * (radius + 1));
        seen.add(CoordinateUtils.getChunkKey(0, 0));
        queue.addLast(CoordinateUtils.getChunkKey(0, 0));
        while (!queue.isEmpty()) {
            final long chunk = queue.removeFirst();
            final int chunkX = CoordinateUtils.getChunkX(chunk);
            final int chunkZ = CoordinateUtils.getChunkZ(chunk);
            final int index = Math.abs(chunkX) + Math.abs(chunkZ);
            final CustomLongArray list = ret[index];
            if (list != null) {
                list.addUnchecked(chunk);
            }
            else {
                (ret[index] = new CustomLongArray(getQ1DistanceSize(index, radius))).addUnchecked(chunk);
            }
            for (int i = 0; i < 4; ++i) {
                final int signInv = -(i >>> 1);
                final int axis = i & 0x1;
                final int dx = (axis - 1 ^ signInv) - signInv;
                final int dz = (-axis ^ signInv) - signInv;
                final int neighbourX = chunkX + dx;
                final int neighbourZ = chunkZ + dz;
                final long neighbour = CoordinateUtils.getChunkKey(neighbourX, neighbourZ);
                if ((neighbourX | neighbourZ) >= 0) {
                    if (Math.max(Math.abs(neighbourX), Math.abs(neighbourZ)) <= radius) {
                        if (seen.add(neighbour)) {
                            queue.addLast(neighbour);
                        }
                    }
                }
            }
        }
        return ret;
    }
    
    private static CustomLongArray spread(final CustomLongArray input, final int size) {
        final LongLinkedOpenHashSet notAdded = new LongLinkedOpenHashSet(input);
        final CustomLongArray added = new CustomLongArray(size);
        while (!notAdded.isEmpty()) {
            if (added.isEmpty()) {
                added.addUnchecked(notAdded.removeLastLong());
            }
            else {
                long maxChunk = -1L;
                int maxDist = 0;
                final LongIterator iterator = notAdded.iterator();
                while (iterator.hasNext()) {
                    final long chunkKey = iterator.nextLong();
                    final int chunkX = CoordinateUtils.getChunkX(chunkKey);
                    final int chunkZ = CoordinateUtils.getChunkZ(chunkKey);
                    int minDist = Integer.MAX_VALUE;
                    final int len = added.size();
                    final long[] addedArr = added.elements();
                    Objects.checkFromToIndex(0, len, addedArr.length);
                    for (final long addedKey : addedArr) {
                        final int addedX = CoordinateUtils.getChunkX(addedKey);
                        final int addedZ = CoordinateUtils.getChunkZ(addedKey);
                        final int dist = Math.max(Math.abs(addedX - chunkX), Math.abs(addedZ - chunkZ));
                        minDist = Math.min(dist, minDist);
                    }
                    if (minDist > maxDist) {
                        maxDist = minDist;
                        maxChunk = chunkKey;
                    }
                }
                if (!notAdded.remove(maxChunk)) {
                    throw new IllegalStateException();
                }
                added.addUnchecked(maxChunk);
            }
        }
        return added;
    }
    
    private static void expandQuadrants(final CustomLongArray input, final int size) {
        final int len = input.size();
        final long[] array = input.elements();
        int writeIndex = size - 1;
        for (int i = len - 1; i >= 0; --i) {
            final long key = array[i];
            final int chunkX = CoordinateUtils.getChunkX(key);
            final int chunkZ = CoordinateUtils.getChunkZ(key);
            if ((chunkX | chunkZ) < 0 || (i != 0 && chunkX == 0 && chunkZ == 0)) {
                throw new IllegalStateException();
            }
            if (chunkZ != 0) {
                array[writeIndex--] = CoordinateUtils.getChunkKey(chunkX, -chunkZ);
            }
            if (chunkX != 0 && chunkZ != 0) {
                array[writeIndex--] = CoordinateUtils.getChunkKey(-chunkX, -chunkZ);
            }
            if (chunkX != 0) {
                array[writeIndex--] = CoordinateUtils.getChunkKey(-chunkX, chunkZ);
            }
            array[writeIndex--] = key;
        }
        input.forceSize(size);
        if (writeIndex != -1) {
            throw new IllegalStateException();
        }
    }
    
    private static long[] generateBFSOrder(final int radius) {
        final CustomLongArray[] byDistance = makeQ1BFS(radius);
        for (int i = 0, len = byDistance.length; i < len; ++i) {
            final CustomLongArray points = byDistance[i];
            final int expectedSize = getDistanceSize(i, radius);
            final CustomLongArray spread = spread(points, expectedSize);
            expandQuadrants(spread, expectedSize);
            byDistance[i] = spread;
        }
        final CustomLongArray ret = new CustomLongArray((2 * radius + 1) * (2 * radius + 1));
        for (final CustomLongArray dist : byDistance) {
            ret.addAll(dist);
        }
        return ret.elements();
    }
    
    static {
        SEARCH_RADIUS_ITERATION_LIST = new long[MoonriseConstants.MAX_VIEW_DISTANCE + 2 + 1][];
        for (int i = 0; i < ParallelSearchRadiusIteration.SEARCH_RADIUS_ITERATION_LIST.length; ++i) {
            ParallelSearchRadiusIteration.SEARCH_RADIUS_ITERATION_LIST[i] = generateBFSOrder(i);
        }
    }
    
    private static class CustomLongArray extends LongArrayList
    {
        public CustomLongArray() {
        }
        
        public CustomLongArray(final int expected) {
            super(expected);
        }
        
        public boolean addAll(final CustomLongArray list) {
            this.addElements(super.size, list.a, 0, list.size);
            return list.size != 0;
        }
        
        public void addUnchecked(final long value) {
            super.a[super.size++] = value;
        }
        
        public void forceSize(final int to) {
            super.size = to;
        }
        
        @Override
        public int hashCode() {
            long h = 1L;
            Objects.checkFromToIndex(0, super.size, super.a.length);
            for (int i = 0; i < super.size; ++i) {
                h = HashCommon.mix(h + super.a[i]);
            }
            return (int)h;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (o == this) {
                return true;
            }
            if (o instanceof final CustomLongArray other) {
                return super.size == other.size && Arrays.equals(super.a, 0, super.size, other.a, 0, super.size);
            }
            return false;
        }
    }
    
    private static final class BasicFIFOLQueue
    {
        private final long[] values;
        private int head;
        private int tail;
        
        public BasicFIFOLQueue(final int cap) {
            if (cap <= 1) {
                throw new IllegalArgumentException();
            }
            this.values = new long[cap];
        }
        
        public boolean isEmpty() {
            return this.head == this.tail;
        }
        
        public long removeFirst() {
            final long ret = this.values[this.head];
            if (this.head == this.tail) {
                throw new IllegalStateException();
            }
            ++this.head;
            if (this.head == this.values.length) {
                this.head = 0;
            }
            return ret;
        }
        
        public void addLast(final long value) {
            this.values[this.tail++] = value;
            if (this.tail == this.head) {
                throw new IllegalStateException();
            }
            if (this.tail == this.values.length) {
                this.tail = 0;
            }
        }
    }
}
