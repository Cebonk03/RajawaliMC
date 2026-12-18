package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;

public final class Delayed26WayDistancePropagator3D {
   protected final Delayed8WayDistancePropagator2D.LevelMap levels = new Delayed8WayDistancePropagator2D.LevelMap(16384, 0.6F);
   protected final Long2ByteOpenHashMap sources = new Long2ByteOpenHashMap(4096, 0.6F);
   protected final LongLinkedOpenHashSet updatedSources = new LongLinkedOpenHashSet();
   protected final Delayed26WayDistancePropagator3D.LevelChangeCallback changeCallback;
   protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelIncreaseWorkQueues = new Delayed8WayDistancePropagator2D.WorkQueue[64];
   protected final Delayed8WayDistancePropagator2D.WorkQueue[] levelRemoveWorkQueues;
   protected long levelIncreaseWorkQueueBitset;
   protected long levelRemoveWorkQueueBitset;

   public Delayed26WayDistancePropagator3D() {
      this(null);
   }

   public Delayed26WayDistancePropagator3D(Delayed26WayDistancePropagator3D.LevelChangeCallback changeCallback) {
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

   public int getLevel(int x, int y, int z) {
      return this.levels.get(CoordinateUtils.getChunkSectionKey(x, y, z));
   }

   public void setSource(int x, int y, int z, int level) {
      this.setSource(CoordinateUtils.getChunkSectionKey(x, y, z), level);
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

   public void removeSource(int x, int y, int z) {
      this.removeSource(CoordinateUtils.getChunkSectionKey(x, y, z));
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
                  int x = CoordinateUtils.getChunkSectionX(coordinate);
                  int y = CoordinateUtils.getChunkSectionY(coordinate);
                  int z = CoordinateUtils.getChunkSectionZ(coordinate);

                  for (int dy = -1; dy <= 1; dy++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        for (int dx = -1; dx <= 1; dx++) {
                           if ((dy | dz | dx) != 0) {
                              long neighbourCoordinate = CoordinateUtils.getChunkSectionKey(dx + x, dy + y, dz + z);
                              this.addToIncreaseWorkQueue(neighbourCoordinate, neighbourLevel);
                           }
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
                     int x = CoordinateUtils.getChunkSectionX(coordinate);
                     int y = CoordinateUtils.getChunkSectionY(coordinate);
                     int z = CoordinateUtils.getChunkSectionZ(coordinate);

                     for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                           for (int dx = -1; dx <= 1; dx++) {
                              if ((dy | dz | dx) != 0) {
                                 long neighbourCoordinate = CoordinateUtils.getChunkSectionKey(dx + x, dy + y, dz + z);
                                 this.addToRemoveWorkQueue(neighbourCoordinate, neighbourLevel);
                              }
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
}
