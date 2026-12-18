package ca.spottedleaf.concurrentutil.lock;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.util.IntPairUtil;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;

public final class ReentrantAreaLock {
   public final int coordinateShift;
   private final ConcurrentLong2ReferenceChainedHashTable<ReentrantAreaLock.Node> nodes = ConcurrentLong2ReferenceChainedHashTable.createWithCapacity(128, 0.2F);

   public ReentrantAreaLock(final int coordinateShift) {
      this.coordinateShift = coordinateShift;
   }

   public boolean isHeldByCurrentThread(final int x, final int y) {
      Thread currThread = Thread.currentThread();
      int shift = this.coordinateShift;
      int sectionX = x >> shift;
      int sectionY = y >> shift;
      long coordinate = IntPairUtil.key(sectionX, sectionY);
      ReentrantAreaLock.Node node = this.nodes.get(coordinate);
      return node != null && node.thread == currThread;
   }

   public boolean isHeldByCurrentThread(final int centerX, final int centerY, final int radius) {
      return this.isHeldByCurrentThread(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
   }

   public boolean isHeldByCurrentThread(final int fromX, final int fromY, final int toX, final int toY) {
      if (fromX <= toX && fromY <= toY) {
         Thread currThread = Thread.currentThread();
         int shift = this.coordinateShift;
         int fromSectionX = fromX >> shift;
         int fromSectionY = fromY >> shift;
         int toSectionX = toX >> shift;
         int toSectionY = toY >> shift;

         for (int currY = fromSectionY; currY <= toSectionY; currY++) {
            for (int currX = fromSectionX; currX <= toSectionX; currX++) {
               long coordinate = IntPairUtil.key(currX, currY);
               ReentrantAreaLock.Node node = this.nodes.get(coordinate);
               if (node == null || node.thread != currThread) {
                  return false;
               }
            }
         }

         return true;
      } else {
         throw new IllegalArgumentException();
      }
   }

   public ReentrantAreaLock.Node tryLock(final int x, final int y) {
      return this.tryLock(x, y, x, y);
   }

   public ReentrantAreaLock.Node tryLock(final int centerX, final int centerY, final int radius) {
      return this.tryLock(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
   }

   public ReentrantAreaLock.Node tryLock(final int fromX, final int fromY, final int toX, final int toY) {
      if (fromX <= toX && fromY <= toY) {
         Thread currThread = Thread.currentThread();
         int shift = this.coordinateShift;
         int fromSectionX = fromX >> shift;
         int fromSectionY = fromY >> shift;
         int toSectionX = toX >> shift;
         int toSectionY = toY >> shift;
         long[] areaAffected = new long[(toSectionX - fromSectionX + 1) * (toSectionY - fromSectionY + 1)];
         int areaAffectedLen = 0;
         ReentrantAreaLock.Node ret = new ReentrantAreaLock.Node(this, areaAffected, currThread);
         boolean failed = false;

         for (int currY = fromSectionY; currY <= toSectionY; currY++) {
            for (int currX = fromSectionX; currX <= toSectionX; currX++) {
               long coordinate = IntPairUtil.key(currX, currY);
               ReentrantAreaLock.Node prev = this.nodes.putIfAbsent(coordinate, ret);
               if (prev == null) {
                  areaAffected[areaAffectedLen++] = coordinate;
               } else if (prev.thread != currThread) {
                  failed = true;
                  break;
               }
            }
         }

         if (!failed) {
            return ret;
         }

         if (areaAffectedLen != 0) {
            for (int i = 0; i < areaAffectedLen; i++) {
               long key = areaAffected[i];
               if (this.nodes.remove(key) != ret) {
                  throw new IllegalStateException();
               }
            }

            int var20 = false;

            Thread unpark;
            while ((unpark = ret.pollOrBlockAdds()) != null) {
               LockSupport.unpark(unpark);
            }
         }

         return null;
      } else {
         throw new IllegalArgumentException();
      }
   }

   public ReentrantAreaLock.Node lock(final int x, final int y) {
      Thread currThread = Thread.currentThread();
      int shift = this.coordinateShift;
      int sectionX = x >> shift;
      int sectionY = y >> shift;
      long coordinate = IntPairUtil.key(sectionX, sectionY);
      long[] areaAffected = new long[]{coordinate};
      ReentrantAreaLock.Node ret = new ReentrantAreaLock.Node(this, areaAffected, currThread);
      long failures = 0L;

      while (true) {
         ReentrantAreaLock.Node prev = this.nodes.putIfAbsent(coordinate, ret);
         if (prev == null) {
            ret.areaAffectedLen = 1;
            return ret;
         }

         if (prev.thread == currThread) {
            return ret;
         }

         ReentrantAreaLock.Node park = prev;
         if (++failures > 128L && park.add(currThread)) {
            LockSupport.park(park);
         } else if (failures >= 128L) {
            if (failures < 1200L) {
               LockSupport.parkNanos(park, 1000L);
               failures++;
            } else {
               Thread.yield();
               LockSupport.parkNanos(park, 100000L * failures);
               failures++;
            }
         } else {
            for (long i = 0L; i < failures; i++) {
               Thread.onSpinWait();
            }

            failures <<= 1;
         }
      }
   }

   public ReentrantAreaLock.Node lock(final int centerX, final int centerY, final int radius) {
      return this.lock(centerX - radius, centerY - radius, centerX + radius, centerY + radius);
   }

   public ReentrantAreaLock.Node lock(final int fromX, final int fromY, final int toX, final int toY) {
      if (fromX <= toX && fromY <= toY) {
         Thread currThread = Thread.currentThread();
         int shift = this.coordinateShift;
         int fromSectionX = fromX >> shift;
         int fromSectionY = fromY >> shift;
         int toSectionX = toX >> shift;
         int toSectionY = toY >> shift;
         if ((fromSectionX ^ toSectionX | fromSectionY ^ toSectionY) == 0) {
            return this.lock(fromX, fromY);
         }

         long[] areaAffected = new long[(toSectionX - fromSectionX + 1) * (toSectionY - fromSectionY + 1)];
         int areaAffectedLen = 0;
         ReentrantAreaLock.Node ret = new ReentrantAreaLock.Node(this, areaAffected, currThread);
         long failures = 0L;

         while (true) {
            ReentrantAreaLock.Node park = null;
            boolean addedToArea = false;
            boolean alreadyOwned = false;
            boolean allOwned = true;

            for (int currY = fromSectionY; currY <= toSectionY; currY++) {
               for (int currX = fromSectionX; currX <= toSectionX; currX++) {
                  long coordinate = IntPairUtil.key(currX, currY);
                  ReentrantAreaLock.Node prev = this.nodes.putIfAbsent(coordinate, ret);
                  if (prev == null) {
                     addedToArea = true;
                     allOwned = false;
                     areaAffected[areaAffectedLen++] = coordinate;
                  } else if (prev.thread != currThread) {
                     park = prev;
                     alreadyOwned = true;
                     break;
                  }
               }
            }

            if (park != null && addedToArea || park == null && alreadyOwned && !allOwned) {
               for (int i = 0; i < areaAffectedLen; i++) {
                  long key = areaAffected[i];
                  if (this.nodes.remove(key) != ret) {
                     throw new IllegalStateException();
                  }
               }

               areaAffectedLen = 0;

               Thread unpark;
               while ((unpark = ret.pollOrBlockAdds()) != null) {
                  LockSupport.unpark(unpark);
               }
            }

            if (park == null) {
               if (alreadyOwned && !allOwned) {
                  throw new IllegalStateException("Improper lock usage: Should never acquire intersecting areas");
               }

               ret.areaAffectedLen = areaAffectedLen;
               return ret;
            }

            if (++failures > 128L && park.add(currThread)) {
               LockSupport.park(park);
            } else if (failures >= 128L) {
               if (failures < 1200L) {
                  LockSupport.parkNanos(park, 1000L);
                  failures++;
               } else {
                  Thread.yield();
                  LockSupport.parkNanos(park, 100000L * failures);
                  failures++;
               }
            } else {
               for (long i = 0L; i < failures; i++) {
                  Thread.onSpinWait();
               }

               failures <<= 1;
            }

            if (addedToArea) {
               ret.allowAdds();
            }
         }
      } else {
         throw new IllegalArgumentException();
      }
   }

   public void unlock(final ReentrantAreaLock.Node node) {
      if (node.lock != this) {
         throw new IllegalStateException("Unlock target lock mismatch");
      }

      long[] areaAffected = node.areaAffected;
      int areaAffectedLen = node.areaAffectedLen;
      if (areaAffectedLen != 0) {
         Objects.checkFromToIndex(0, areaAffectedLen, areaAffected.length);

         for (int i = 0; i < areaAffectedLen; i++) {
            long coordinate = areaAffected[i];
            if (this.nodes.remove(coordinate, node) != node) {
               throw new IllegalStateException();
            }
         }

         Thread unpark;
         while ((unpark = node.pollOrBlockAdds()) != null) {
            LockSupport.unpark(unpark);
         }
      }
   }

   public static final class Node extends MultiThreadedQueue<Thread> {
      private final ReentrantAreaLock lock;
      private final long[] areaAffected;
      private int areaAffectedLen;
      private final Thread thread;

      private Node(final ReentrantAreaLock lock, final long[] areaAffected, final Thread thread) {
         this.lock = lock;
         this.areaAffected = areaAffected;
         this.thread = thread;
      }

      @Override
      public String toString() {
         return "Node{areaAffected=" + IntPairUtil.toString(this.areaAffected, 0, this.areaAffectedLen) + ", thread=" + this.thread + "}";
      }
   }
}
