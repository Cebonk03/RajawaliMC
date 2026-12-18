package ca.spottedleaf.moonrise.patches.chunk_system.util;

import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.MoonriseConstants;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import java.util.Objects;

public final class ParallelSearchRadiusIteration {
   private static final long[][] SEARCH_RADIUS_ITERATION_LIST = new long[MoonriseConstants.MAX_VIEW_DISTANCE + 2 + 1][];

   public static long[] getSearchIteration(int radius) {
      return SEARCH_RADIUS_ITERATION_LIST[Math.min(SEARCH_RADIUS_ITERATION_LIST.length - 1, radius)];
   }

   private static int getDistanceSize(int radius, int max) {
      if (radius == 0) {
         return 1;
      }

      int diff = radius - max;
      return diff <= 0 ? 4 * radius : 4 * (max - Math.max(0, diff - 1));
   }

   private static int getQ1DistanceSize(int radius, int max) {
      if (radius == 0) {
         return 1;
      }

      int diff = radius - max;
      return diff <= 0 ? radius + 1 : max - diff + 1;
   }

   private static ParallelSearchRadiusIteration.CustomLongArray[] makeQ1BFS(int radius) {
      ParallelSearchRadiusIteration.CustomLongArray[] ret = new ParallelSearchRadiusIteration.CustomLongArray[2 * radius + 1];
      ParallelSearchRadiusIteration.BasicFIFOLQueue queue = new ParallelSearchRadiusIteration.BasicFIFOLQueue(Math.max(1, 4 * radius) + 1);
      LongOpenHashSet seen = new LongOpenHashSet((radius + 1) * (radius + 1));
      seen.add(CoordinateUtils.getChunkKey(0, 0));
      queue.addLast(CoordinateUtils.getChunkKey(0, 0));

      while (!queue.isEmpty()) {
         long chunk = queue.removeFirst();
         int chunkX = CoordinateUtils.getChunkX(chunk);
         int chunkZ = CoordinateUtils.getChunkZ(chunk);
         int index = Math.abs(chunkX) + Math.abs(chunkZ);
         ParallelSearchRadiusIteration.CustomLongArray list = ret[index];
         if (list != null) {
            list.addUnchecked(chunk);
         } else {
            (ret[index] = new ParallelSearchRadiusIteration.CustomLongArray(getQ1DistanceSize(index, radius))).addUnchecked(chunk);
         }

         for (int i = 0; i < 4; i++) {
            int signInv = -(i >>> 1);
            int axis = i & 1;
            int dx = (axis - 1 ^ signInv) - signInv;
            int dz = (-axis ^ signInv) - signInv;
            int neighbourX = chunkX + dx;
            int neighbourZ = chunkZ + dz;
            long neighbour = CoordinateUtils.getChunkKey(neighbourX, neighbourZ);
            if ((neighbourX | neighbourZ) >= 0 && Math.max(Math.abs(neighbourX), Math.abs(neighbourZ)) <= radius && seen.add(neighbour)) {
               queue.addLast(neighbour);
            }
         }
      }

      return ret;
   }

   private static ParallelSearchRadiusIteration.CustomLongArray spread(ParallelSearchRadiusIteration.CustomLongArray input, int size) {
      LongLinkedOpenHashSet notAdded = new LongLinkedOpenHashSet(input);
      ParallelSearchRadiusIteration.CustomLongArray added = new ParallelSearchRadiusIteration.CustomLongArray(size);

      while (!notAdded.isEmpty()) {
         if (added.isEmpty()) {
            added.addUnchecked(notAdded.removeLastLong());
         } else {
            long maxChunk = -1L;
            int maxDist = 0;
            LongIterator iterator = notAdded.iterator();

            while (iterator.hasNext()) {
               long chunkKey = iterator.nextLong();
               int chunkX = CoordinateUtils.getChunkX(chunkKey);
               int chunkZ = CoordinateUtils.getChunkZ(chunkKey);
               int minDist = Integer.MAX_VALUE;
               int len = added.size();
               long[] addedArr = added.elements();
               Objects.checkFromToIndex(0, len, addedArr.length);

               for (int i = 0; i < len; i++) {
                  long addedKey = addedArr[i];
                  int addedX = CoordinateUtils.getChunkX(addedKey);
                  int addedZ = CoordinateUtils.getChunkZ(addedKey);
                  int dist = Math.max(Math.abs(addedX - chunkX), Math.abs(addedZ - chunkZ));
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

   private static void expandQuadrants(ParallelSearchRadiusIteration.CustomLongArray input, int size) {
      int len = input.size();
      long[] array = input.elements();
      int writeIndex = size - 1;

      for (int i = len - 1; i >= 0; i--) {
         long key = array[i];
         int chunkX = CoordinateUtils.getChunkX(key);
         int chunkZ = CoordinateUtils.getChunkZ(key);
         if ((chunkX | chunkZ) < 0 || i != 0 && chunkX == 0 && chunkZ == 0) {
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

   private static long[] generateBFSOrder(int radius) {
      ParallelSearchRadiusIteration.CustomLongArray[] byDistance = makeQ1BFS(radius);
      int i = 0;

      for (int len = byDistance.length; i < len; i++) {
         ParallelSearchRadiusIteration.CustomLongArray points = byDistance[i];
         int expectedSize = getDistanceSize(i, radius);
         ParallelSearchRadiusIteration.CustomLongArray spread = spread(points, expectedSize);
         expandQuadrants(spread, expectedSize);
         byDistance[i] = spread;
      }

      ParallelSearchRadiusIteration.CustomLongArray ret = new ParallelSearchRadiusIteration.CustomLongArray((2 * radius + 1) * (2 * radius + 1));

      for (ParallelSearchRadiusIteration.CustomLongArray dist : byDistance) {
         ret.addAll(dist);
      }

      return ret.elements();
   }

   static {
      for (int i = 0; i < SEARCH_RADIUS_ITERATION_LIST.length; i++) {
         SEARCH_RADIUS_ITERATION_LIST[i] = generateBFSOrder(i);
      }
   }

   private static final class BasicFIFOLQueue {
      private final long[] values;
      private int head;
      private int tail;

      public BasicFIFOLQueue(int cap) {
         if (cap <= 1) {
            throw new IllegalArgumentException();
         }

         this.values = new long[cap];
      }

      public boolean isEmpty() {
         return this.head == this.tail;
      }

      public long removeFirst() {
         long ret = this.values[this.head];
         if (this.head == this.tail) {
            throw new IllegalStateException();
         }

         this.head++;
         if (this.head == this.values.length) {
            this.head = 0;
         }

         return ret;
      }

      public void addLast(long value) {
         this.values[this.tail++] = value;
         if (this.tail == this.head) {
            throw new IllegalStateException();
         }

         if (this.tail == this.values.length) {
            this.tail = 0;
         }
      }
   }

   private static class CustomLongArray extends LongArrayList {
      public CustomLongArray() {
      }

      public CustomLongArray(int expected) {
         super(expected);
      }

      public boolean addAll(ParallelSearchRadiusIteration.CustomLongArray list) {
         this.addElements(super.size, list.a, 0, list.size);
         return list.size != 0;
      }

      public void addUnchecked(long value) {
         super.a[super.size++] = value;
      }

      public void forceSize(int to) {
         super.size = to;
      }

      @Override
      public int hashCode() {
         long h = 1L;
         Objects.checkFromToIndex(0, super.size, super.a.length);

         for (int i = 0; i < super.size; i++) {
            h = HashCommon.mix(h + super.a[i]);
         }

         return (int)h;
      }

      @Override
      public boolean equals(Object o) {
         if (o == this) {
            return true;
         } else {
            return !(o instanceof ParallelSearchRadiusIteration.CustomLongArray other)
               ? false
               : super.size == other.size && Arrays.equals(super.a, 0, super.size, other.a, 0, super.size);
         }
      }
   }
}
