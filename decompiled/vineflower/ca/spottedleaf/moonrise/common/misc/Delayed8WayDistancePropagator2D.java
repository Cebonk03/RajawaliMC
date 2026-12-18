package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.bytes.ByteArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;

public final class Delayed8WayDistancePropagator2D {
   protected final Delayed8WayDistancePropagator2D.LevelMap levels = new Delayed8WayDistancePropagator2D.LevelMap(16384, 0.6F);
   protected final Long2ByteOpenHashMap sources = new Long2ByteOpenHashMap(4096, 0.6F);
   protected final LongLinkedOpenHashSet updatedSources = new LongLinkedOpenHashSet();
   protected final Delayed8WayDistancePropagator2D.LevelChangeCallback changeCallback;
   protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelIncreaseWorkQueues = new Delayed8WayDistancePropagator2D.WorkQueue[64];
   protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelRemoveWorkQueues;
   protected long levelIncreaseWorkQueueBitset;
   protected long levelRemoveWorkQueueBitset;

   public Delayed8WayDistancePropagator2D() {
      this(null);
   }

   public Delayed8WayDistancePropagator2D(Delayed8WayDistancePropagator2D.LevelChangeCallback changeCallback) {
      for (int i = 0; i < this.levelIncreaseWorkQueues.length; i++) {
         this.levelIncreaseWorkQueues[i] = new Delayed8WayDistancePropagator2D.WorkQueue();
      }

      this.levelRemoveWorkQueues = new Delayed8WayDistancePropagator2D.WorkQueue[64];

      for (int i = 0; i < this.levelRemoveWorkQueues.length; i++) {
         this.levelRemoveWorkQueues[i] = new Delayed8WayDistancePropagator2D.WorkQueue();
      }

      this.changeCallback = changeCallback;
   }

   public int getLevel(long pos) {
      return this.levels.get(pos);
   }

   public int getLevel(int x, int z) {
      return this.levels.get(CoordinateUtils.getChunkKey(x, z));
   }

   public void setSource(int x, int z, int level) {
      this.setSource(CoordinateUtils.getChunkKey(x, z), level);
   }

   public void setSource(long coordinate, int level) {
      if ((level & 63) == level && level != 0) {
         byte byteLevel = (byte)level;
         byte oldLevel = this.sources.put(coordinate, byteLevel);
         if (oldLevel != byteLevel) {
            this.updatedSources.add(coordinate);
         }
      } else {
         throw new IllegalArgumentException("Level must be in (0, 63], not " + level);
      }
   }

   public void removeSource(int x, int z) {
      this.removeSource(CoordinateUtils.getChunkKey(x, z));
   }

   public void removeSource(long coordinate) {
      if (this.sources.remove(coordinate) != 0) {
         this.updatedSources.add(coordinate);
      }
   }

   protected final void addToIncreaseWorkQueue(long coordinate, byte level) {
      Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[level];
      queue.queuedCoordinates.enqueue(coordinate);
      queue.queuedLevels.enqueue(level);
      this.levelIncreaseWorkQueueBitset |= 1L << level;
   }

   protected final void addToIncreaseWorkQueue(long coordinate, byte index, byte level) {
      Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[index];
      queue.queuedCoordinates.enqueue(coordinate);
      queue.queuedLevels.enqueue(level);
      this.levelIncreaseWorkQueueBitset |= 1L << index;
   }

   protected final void addToRemoveWorkQueue(long coordinate, byte level) {
      Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelRemoveWorkQueues[level];
      queue.queuedCoordinates.enqueue(coordinate);
      queue.queuedLevels.enqueue(level);
      this.levelRemoveWorkQueueBitset |= 1L << level;
   }

   public boolean propagateUpdates() {
      if (this.updatedSources.isEmpty()) {
         return false;
      }

      boolean ret = false;
      LongIterator iterator = this.updatedSources.iterator();

      while (iterator.hasNext()) {
         long coordinate = iterator.nextLong();
         byte currentLevel = this.levels.get(coordinate);
         byte updatedSource = this.sources.get(coordinate);
         if (currentLevel != updatedSource) {
            ret = true;
            if (updatedSource > currentLevel) {
               this.addToIncreaseWorkQueue(coordinate, updatedSource);
            } else {
               this.addToRemoveWorkQueue(coordinate, currentLevel);
            }
         }
      }

      this.updatedSources.clear();
      this.propagateIncreases();
      this.propagateDecreases();
      return ret;
   }

   protected void propagateIncreases() {
      for (int queueIndex = 63 ^ Long.numberOfLeadingZeros(this.levelIncreaseWorkQueueBitset);
         this.levelIncreaseWorkQueueBitset != 0L;
         queueIndex = 63 ^ Long.numberOfLeadingZeros(this.levelIncreaseWorkQueueBitset)
      ) {
         Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelIncreaseWorkQueues[queueIndex];

         while (!queue.queuedLevels.isEmpty()) {
            long coordinate = queue.queuedCoordinates.removeFirstLong();
            byte level = queue.queuedLevels.removeFirstByte();
            boolean neighbourCheck = level < 0;
            byte currentLevel;
            if (neighbourCheck) {
               level = (byte)(-level);
               currentLevel = this.levels.get(coordinate);
            } else {
               currentLevel = this.levels.putIfGreater(coordinate, level);
            }

            if (neighbourCheck ? currentLevel == level : currentLevel < level) {
               if (this.changeCallback != null) {
                  this.changeCallback.onLevelUpdate(coordinate, currentLevel, level);
               }

               if (level != 1) {
                  byte neighbourLevel = (byte)(level - 1);
                  int x = (int)coordinate;
                  int z = (int)(coordinate >>> 32);

                  for (int dx = -1; dx <= 1; dx++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        if ((dx | dz) != 0) {
                           long neighbourCoordinate = CoordinateUtils.getChunkKey(x + dx, z + dz);
                           this.addToIncreaseWorkQueue(neighbourCoordinate, neighbourLevel);
                        }
                     }
                  }
               }
            }
         }

         this.levelIncreaseWorkQueueBitset ^= 1L << queueIndex;
      }
   }

   protected void propagateDecreases() {
      for (int queueIndex = 63 ^ Long.numberOfLeadingZeros(this.levelRemoveWorkQueueBitset);
         this.levelRemoveWorkQueueBitset != 0L;
         queueIndex = 63 ^ Long.numberOfLeadingZeros(this.levelRemoveWorkQueueBitset)
      ) {
         Delayed8WayDistancePropagator2D.WorkQueue queue = this.levelRemoveWorkQueues[queueIndex];

         while (!queue.queuedLevels.isEmpty()) {
            long coordinate = queue.queuedCoordinates.removeFirstLong();
            byte level = queue.queuedLevels.removeFirstByte();
            byte currentLevel = this.levels.removeIfGreaterOrEqual(coordinate, level);
            if (currentLevel != 0) {
               if (currentLevel > level) {
                  this.addToIncreaseWorkQueue(coordinate, currentLevel, (byte)(-currentLevel));
               } else {
                  if (this.changeCallback != null) {
                     this.changeCallback.onLevelUpdate(coordinate, currentLevel, (byte)0);
                  }

                  byte source = this.sources.get(coordinate);
                  if (source != 0) {
                     this.addToIncreaseWorkQueue(coordinate, source);
                  }

                  if (level != 0) {
                     byte neighbourLevel = (byte)(level - 1);
                     int x = (int)coordinate;
                     int z = (int)(coordinate >>> 32);

                     for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                           if ((dx | dz) != 0) {
                              long neighbourCoordinate = CoordinateUtils.getChunkKey(x + dx, z + dz);
                              this.addToRemoveWorkQueue(neighbourCoordinate, neighbourLevel);
                           }
                        }
                     }
                  }
               }
            }
         }

         this.levelRemoveWorkQueueBitset ^= 1L << queueIndex;
      }

      this.propagateIncreases();
   }

   @FunctionalInterface
   public interface LevelChangeCallback {
      void onLevelUpdate(long var1, byte var3, byte var4);
   }

   protected static final class LevelMap extends Long2ByteOpenHashMap {
      public LevelMap() {
      }

      public LevelMap(int expected, float loadFactor) {
         super(expected, loadFactor);
      }

      private int find(long k) {
         if (k == 0L) {
            return this.containsNullKey ? this.n : -(this.n + 1);
         }

         long[] key = this.key;
         long curr;
         int pos;
         if ((curr = key[pos = (int)HashCommon.mix(k) & this.mask]) == 0L) {
            return -(pos + 1);
         }

         if (k == curr) {
            return pos;
         }

         while ((curr = key[pos = pos + 1 & this.mask]) != 0L) {
            if (k == curr) {
               return pos;
            }
         }

         return -(pos + 1);
      }

      private void insert(int pos, long k, byte v) {
         if (pos == this.n) {
            this.containsNullKey = true;
         }

         this.key[pos] = k;
         this.value[pos] = v;
         if (this.size++ >= this.maxFill) {
            this.rehash(HashCommon.arraySize(this.size + 1, this.f));
         }
      }

      public byte putIfGreater(long key, byte value) {
         int pos = this.find(key);
         if (pos < 0) {
            if (this.defRetValue < value) {
               this.insert(-pos - 1, key, value);
            }

            return this.defRetValue;
         } else {
            byte curr = this.value[pos];
            if (value > curr) {
               this.value[pos] = value;
               return curr;
            } else {
               return curr;
            }
         }
      }

      private void removeEntry(int pos) {
         this.size--;
         this.shiftKeys(pos);
         if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
            this.rehash(this.n / 2);
         }
      }

      private void removeNullEntry() {
         this.containsNullKey = false;
         this.size--;
         if (this.n > this.minN && this.size < this.maxFill / 4 && this.n > 16) {
            this.rehash(this.n / 2);
         }
      }

      public byte removeIfGreaterOrEqual(long key, byte value) {
         if (key == 0L) {
            if (!this.containsNullKey) {
               return this.defRetValue;
            } else {
               byte current = this.value[this.n];
               if (value >= current) {
                  this.removeNullEntry();
                  return current;
               } else {
                  return current;
               }
            }
         } else {
            long[] keys = this.key;
            byte[] values = this.value;
            long curr;
            int pos;
            if ((curr = keys[pos = (int)HashCommon.mix(key) & this.mask]) == 0L) {
               return this.defRetValue;
            }

            if (key == curr) {
               byte current = values[pos];
               if (value >= current) {
                  this.removeEntry(pos);
                  return current;
               } else {
                  return current;
               }
            } else {
               while ((curr = keys[pos = pos + 1 & this.mask]) != 0L) {
                  if (key == curr) {
                     byte current = values[pos];
                     if (value >= current) {
                        this.removeEntry(pos);
                        return current;
                     }

                     return current;
                  }
               }

               return this.defRetValue;
            }
         }
      }
   }

   protected static final class NoResizeByteArrayFIFODeque extends ByteArrayFIFOQueue {
      public byte removeFirstByte() {
         byte t = this.array[this.start];
         if (++this.start == this.length) {
            this.start = 0;
         }

         return t;
      }
   }

   protected static final class NoResizeLongArrayFIFODeque extends LongArrayFIFOQueue {
      public long removeFirstLong() {
         long t = this.array[this.start];
         if (++this.start == this.length) {
            this.start = 0;
         }

         return t;
      }
   }

   protected static final class WorkQueue {
      public final Delayed8WayDistancePropagator2D.NoResizeLongArrayFIFODeque queuedCoordinates = new Delayed8WayDistancePropagator2D.NoResizeLongArrayFIFODeque();
      public final Delayed8WayDistancePropagator2D.NoResizeByteArrayFIFODeque queuedLevels = new Delayed8WayDistancePropagator2D.NoResizeByteArrayFIFODeque();
   }
}
