package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.lock.ReentrantAreaLock;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.task.ChunkProgressionTask;
import it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.Short2ByteMap.Entry;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.locks.LockSupport;

public abstract class ThreadedTicketLevelPropagator {
   public static final int SECTION_SHIFT = 6;
   public static final int SECTION_SIZE = 64;
   private static final int LEVEL_BITS = 6;
   private static final int LEVEL_COUNT = 64;
   private static final int MIN_SOURCE_LEVEL = 1;
   private static final int MAX_SOURCE_LEVEL = 62;
   private final ThreadedTicketLevelPropagator.UpdateQueue updateQueue = new ThreadedTicketLevelPropagator.UpdateQueue();
   private final ConcurrentLong2ReferenceChainedHashTable<ThreadedTicketLevelPropagator.Section> sections = new ConcurrentLong2ReferenceChainedHashTable<>();

   private static int getMaxSchedulingRadius() {
      return 2 * ChunkTaskScheduler.getMaxAccessRadius();
   }

   public void setSource(int posX, int posZ, int to) {
      if (to >= 1 && to <= 62) {
         int sectionX = posX >> 6;
         int sectionZ = posZ >> 6;
         long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
         ThreadedTicketLevelPropagator.Section section = this.sections.get(coordinate);
         if (section == null && null != this.sections.putIfAbsent(coordinate, section = new ThreadedTicketLevelPropagator.Section(sectionX, sectionZ))) {
            throw new IllegalStateException("Race condition while creating new section");
         }

         int localIdx = posX & 63 | (posZ & 63) << 6;
         short sLocalIdx = (short)localIdx;
         short sourceAndLevel = section.levels[localIdx];
         int currentSource = sourceAndLevel >>> 8 & 0xFF;
         if (currentSource == to) {
            section.queuedSources.replace(sLocalIdx, (byte)to);
         } else {
            if (section.queuedSources.put(sLocalIdx, (byte)to) == -1 && section.queuedSources.size() == 1) {
               this.queueSectionUpdate(section);
            }
         }
      } else {
         throw new IllegalArgumentException("Source: " + to);
      }
   }

   public void removeSource(int posX, int posZ) {
      int sectionX = posX >> 6;
      int sectionZ = posZ >> 6;
      long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
      ThreadedTicketLevelPropagator.Section section = this.sections.get(coordinate);
      if (section != null) {
         int localIdx = posX & 63 | (posZ & 63) << 6;
         short sLocalIdx = (short)localIdx;
         int currentSource = section.levels[localIdx] >>> 8 & 0xFF;
         if (currentSource == 0) {
            section.queuedSources.replace(sLocalIdx, (byte)0);
         } else {
            if (section.queuedSources.put(sLocalIdx, (byte)0) == -1 && section.queuedSources.size() == 1) {
               this.queueSectionUpdate(section);
            }
         }
      }
   }

   private void queueSectionUpdate(ThreadedTicketLevelPropagator.Section section) {
      this.updateQueue.append(new ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode(section, null));
   }

   public boolean hasPendingUpdates() {
      return !this.updateQueue.isEmpty();
   }

   protected abstract void processLevelUpdates(Long2ByteLinkedOpenHashMap var1);

   protected abstract void processSchedulingUpdates(Long2ByteLinkedOpenHashMap var1, List<ChunkProgressionTask> var2, List<NewChunkHolder> var3);

   public boolean performUpdate(
      int sectionX, int sectionZ, ReentrantAreaLock schedulingLock, List<ChunkProgressionTask> scheduledTasks, List<NewChunkHolder> changedFullStatus
   ) {
      if (!this.hasPendingUpdates()) {
         return false;
      } else {
         long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
         ThreadedTicketLevelPropagator.Section section = this.sections.get(coordinate);
         if (section != null && !section.queuedSources.isEmpty()) {
            ThreadedTicketLevelPropagator.Propagator propagator = ThreadedTicketLevelPropagator.Propagator.acquirePropagator();
            boolean ret = this.performUpdate(section, null, propagator, null, schedulingLock, scheduledTasks, changedFullStatus);
            ThreadedTicketLevelPropagator.Propagator.returnPropagator(propagator);
            return ret;
         } else {
            return false;
         }
      }
   }

   private boolean performUpdate(
      ThreadedTicketLevelPropagator.Section section,
      ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node,
      ThreadedTicketLevelPropagator.Propagator propagator,
      ReentrantAreaLock ticketLock,
      ReentrantAreaLock schedulingLock,
      List<ChunkProgressionTask> scheduledTasks,
      List<NewChunkHolder> changedFullStatus
   ) {
      int sectionX = section.sectionX;
      int sectionZ = section.sectionZ;
      int rad1MinX = sectionX - 1 << 6;
      int rad1MinZ = sectionZ - 1 << 6;
      int rad1MaxX = sectionX + 1 << 6 | 63;
      int rad1MaxZ = sectionZ + 1 << 6 | 63;
      propagator.setupEncodeOffset(sectionX, sectionZ);
      int coordinateOffset = propagator.coordinateOffset;
      ReentrantAreaLock.Node ticketNode = ticketLock == null ? null : ticketLock.lock(rad1MinX, rad1MinZ, rad1MaxX, rad1MaxZ);

      boolean ret;
      try {
         if (section != this.sections.get(CoordinateUtils.getChunkKey(sectionX, sectionZ))) {
            if (node != null) {
               this.updateQueue.remove(node);
            }

            return false;
         }

         int oldSourceSize = section.sources.size();
         Iterator<Entry> iterator = section.queuedSources.short2ByteEntrySet().fastIterator();

         while (iterator.hasNext()) {
            Entry entry = iterator.next();
            int pos = entry.getShortKey();
            int posX = pos & 63 | sectionX << 6;
            int posZ = pos >> 6 & 63 | sectionZ << 6;
            int newSource = entry.getByteValue();
            short currentEncoded = section.levels[pos];
            int currLevel = currentEncoded & 255;
            int prevSource = currentEncoded >>> 8 & 0xFF;
            if (prevSource != newSource) {
               if ((prevSource >= currLevel || newSource > currLevel) && newSource != currLevel) {
                  section.levels[pos] = (short)(newSource | newSource << 8);
                  propagator.updatedPositions.put(CoordinateUtils.getChunkKey(posX, posZ), (byte)newSource);
                  if (newSource != 0) {
                     propagator.appendToIncreaseQueue(posX + (posZ << 9) + coordinateOffset & 262143L | (newSource & 63L) << 18 | 31524388864L);
                  }

                  if (newSource < currLevel) {
                     propagator.appendToDecreaseQueue(posX + (posZ << 9) + coordinateOffset & 262143L | (currLevel & 63L) << 18 | 31524388864L);
                  }
               } else {
                  section.levels[pos] = (short)(currLevel | newSource << 8);
               }

               if (newSource == 0) {
                  section.sources.remove((short)pos);
               } else if (prevSource == 0) {
                  section.sources.add((short)pos);
               }
            }
         }

         section.queuedSources.clear();
         int newSourceSize = section.sources.size();
         if (oldSourceSize == 0 && newSourceSize != 0) {
            for (int dz = -1; dz <= 1; dz++) {
               for (int dx = -1; dx <= 1; dx++) {
                  if ((dx | dz) != 0) {
                     int offX = dx + sectionX;
                     int offZ = dz + sectionZ;
                     long coordinate = CoordinateUtils.getChunkKey(offX, offZ);
                     ThreadedTicketLevelPropagator.Section neighbour = this.sections
                        .computeIfAbsent(
                           coordinate,
                           keyInMap -> new ThreadedTicketLevelPropagator.Section(CoordinateUtils.getChunkX(keyInMap), CoordinateUtils.getChunkZ(keyInMap))
                        );
                     neighbour.oneRadNeighboursWithSources++;
                     if (neighbour.oneRadNeighboursWithSources <= 0 || neighbour.oneRadNeighboursWithSources > 8) {
                        throw new IllegalStateException(Integer.toString(neighbour.oneRadNeighboursWithSources));
                     }
                  }
               }
            }
         }

         if (propagator.hasUpdates()) {
            propagator.setupCaches(this, sectionX, sectionZ, 1);
            propagator.performDecrease();
            propagator.destroyCaches();
         }

         if (newSourceSize == 0) {
            boolean decrementRef = oldSourceSize != 0;

            for (int dz = -1; dz <= 1; dz++) {
               for (int dx = -1; dx <= 1; dx++) {
                  int offX = dx + sectionX;
                  int offZ = dz + sectionZ;
                  long coordinate = CoordinateUtils.getChunkKey(offX, offZ);
                  ThreadedTicketLevelPropagator.Section neighbour = this.sections.get(coordinate);
                  if (neighbour == null) {
                     if (oldSourceSize != 0 || (dx | dz) == 0) {
                        throw new IllegalStateException("??");
                     }
                  } else {
                     if (decrementRef && (dx | dz) != 0) {
                        neighbour.oneRadNeighboursWithSources--;
                     }

                     if (neighbour.oneRadNeighboursWithSources == 0) {
                        if (neighbour.queuedSources.isEmpty() && neighbour.sources.isEmpty()) {
                           this.sections.remove(coordinate);
                        }
                     } else if (neighbour.oneRadNeighboursWithSources < 0 || neighbour.oneRadNeighboursWithSources > 8) {
                        throw new IllegalStateException(Integer.toString(neighbour.oneRadNeighboursWithSources));
                     }
                  }
               }
            }
         }

         ret = !propagator.updatedPositions.isEmpty();
         if (ret) {
            this.processLevelUpdates(propagator.updatedPositions);
            if (!propagator.updatedPositions.isEmpty()) {
               int maxScheduleRadius = getMaxSchedulingRadius();
               ReentrantAreaLock.Node schedulingNode = schedulingLock.lock(
                  rad1MinX - maxScheduleRadius, rad1MinZ - maxScheduleRadius, rad1MaxX + maxScheduleRadius, rad1MaxZ + maxScheduleRadius
               );

               try {
                  this.processSchedulingUpdates(propagator.updatedPositions, scheduledTasks, changedFullStatus);
               } finally {
                  schedulingLock.unlock(schedulingNode);
               }
            }

            propagator.updatedPositions.clear();
         }
      } finally {
         if (ticketLock != null) {
            ticketLock.unlock(ticketNode);
         }
      }

      if (node != null) {
         this.updateQueue.remove(node);
      }

      return ret;
   }

   public boolean performUpdates(
      ReentrantAreaLock ticketLock, ReentrantAreaLock schedulingLock, List<ChunkProgressionTask> scheduledTasks, List<NewChunkHolder> changedFullStatus
   ) {
      if (this.updateQueue.isEmpty()) {
         return false;
      }

      long maxOrder = this.updateQueue.getLastOrder();
      boolean updated = false;
      ThreadedTicketLevelPropagator.Propagator propagator = null;

      while (true) {
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode toUpdate = this.updateQueue.acquireNextOrWait(maxOrder);
         if (toUpdate == null) {
            if (!this.updateQueue.hasRemainingUpdates(maxOrder)) {
               if (propagator != null) {
                  ThreadedTicketLevelPropagator.Propagator.returnPropagator(propagator);
               }

               return updated;
            }
         } else {
            if (propagator == null) {
               propagator = ThreadedTicketLevelPropagator.Propagator.acquirePropagator();
            }

            updated |= this.performUpdate(toUpdate.section, toUpdate, propagator, ticketLock, schedulingLock, scheduledTasks, changedFullStatus);
         }
      }
   }

   private static final class Propagator {
      private static final ThreadLocal<ThreadedTicketLevelPropagator.Propagator> PROPAGATOR = new ThreadLocal<>();
      private static final int SECTION_RADIUS = 2;
      private static final int SECTION_CACHE_WIDTH = 5;
      private static final int COORDINATE_BITS = 9;
      private static final int COORDINATE_SIZE = 512;
      private final ThreadedTicketLevelPropagator.Section[] sections = new ThreadedTicketLevelPropagator.Section[25];
      private int encodeOffsetX;
      private int encodeOffsetZ;
      private int coordinateOffset;
      private int encodeSectionOffsetX;
      private int encodeSectionOffsetZ;
      private int sectionIndexOffset;
      private static final long ALL_DIRECTIONS_BITSET = 1879L;
      private static final long FLAG_WRITE_LEVEL = 4611686018427387904L;
      private static final long FLAG_RECHECK_LEVEL = Long.MIN_VALUE;
      private long[] increaseQueue = new long[8192];
      private int increaseQueueInitialLength;
      private long[] decreaseQueue = new long[8192];
      private int decreaseQueueInitialLength;
      private final Long2ByteLinkedOpenHashMap updatedPositions = new Long2ByteLinkedOpenHashMap();

      private static ThreadedTicketLevelPropagator.Propagator acquirePropagator() {
         ThreadedTicketLevelPropagator.Propagator ret = PROPAGATOR.get();
         PROPAGATOR.set(null);
         return ret == null ? new ThreadedTicketLevelPropagator.Propagator() : ret;
      }

      private static void returnPropagator(ThreadedTicketLevelPropagator.Propagator propagator) {
         if (PROPAGATOR.get() == null) {
            PROPAGATOR.set(propagator);
         }
      }

      public final boolean hasUpdates() {
         return this.decreaseQueueInitialLength != 0 || this.increaseQueueInitialLength != 0;
      }

      private final void setupEncodeOffset(int centerSectionX, int centerSectionZ) {
         int maxCoordinate = 127;
         this.encodeOffsetX = 127 - (centerSectionX << 6);
         this.encodeOffsetZ = 127 - (centerSectionZ << 6);
         this.coordinateOffset = this.encodeOffsetX + (this.encodeOffsetZ << 9);
         this.encodeSectionOffsetX = 2 - centerSectionX;
         this.encodeSectionOffsetZ = 2 - centerSectionZ;
         this.sectionIndexOffset = this.encodeSectionOffsetX + this.encodeSectionOffsetZ * 5;
      }

      private final void setupCaches(ThreadedTicketLevelPropagator propagator, int centerSectionX, int centerSectionZ, int rad) {
         for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
               int sectionX = centerSectionX + dx;
               int sectionZ = centerSectionZ + dz;
               long coordinate = CoordinateUtils.getChunkKey(sectionX, sectionZ);
               ThreadedTicketLevelPropagator.Section section = propagator.sections.get(coordinate);
               if (section == null) {
                  throw new IllegalStateException("Section at " + coordinate + " should not be null");
               }

               this.setSectionInCache(sectionX, sectionZ, section);
            }
         }
      }

      private final void setSectionInCache(int sectionX, int sectionZ, ThreadedTicketLevelPropagator.Section section) {
         this.sections[sectionX + 5 * sectionZ + this.sectionIndexOffset] = section;
      }

      private final ThreadedTicketLevelPropagator.Section getSection(int sectionX, int sectionZ) {
         return this.sections[sectionX + 5 * sectionZ + this.sectionIndexOffset];
      }

      private final int getLevel(int posX, int posZ) {
         ThreadedTicketLevelPropagator.Section section = this.sections[(posX >> 6) + 5 * (posZ >> 6) + this.sectionIndexOffset];
         return section != null ? section.levels[posX & 63 | (posZ & 63) << 6] & 0xFF : 0;
      }

      private final void setLevel(int posX, int posZ, int to) {
         ThreadedTicketLevelPropagator.Section section = this.sections[(posX >> 6) + 5 * (posZ >> 6) + this.sectionIndexOffset];
         if (section != null) {
            int index = posX & 63 | (posZ & 63) << 6;
            short level = section.levels[index];
            section.levels[index] = (short)(level & -256 | to & 0xFF);
            this.updatedPositions.put(CoordinateUtils.getChunkKey(posX, posZ), (byte)to);
         }
      }

      private final void destroyCaches() {
         Arrays.fill(this.sections, null);
      }

      private final long[] resizeIncreaseQueue() {
         return this.increaseQueue = Arrays.copyOf(this.increaseQueue, Math.max(4, this.increaseQueue.length + (this.increaseQueue.length >>> 1)));
      }

      private final long[] resizeDecreaseQueue() {
         return this.decreaseQueue = Arrays.copyOf(this.decreaseQueue, Math.max(4, this.decreaseQueue.length + (this.decreaseQueue.length >>> 1)));
      }

      private final void appendToIncreaseQueue(long value) {
         int idx = this.increaseQueueInitialLength++;
         long[] queue = this.increaseQueue;
         if (idx >= queue.length) {
            queue = this.resizeIncreaseQueue();
            queue[idx] = value;
         } else {
            queue[idx] = value;
         }
      }

      private final void appendToDecreaseQueue(long value) {
         int idx = this.decreaseQueueInitialLength++;
         long[] queue = this.decreaseQueue;
         if (idx >= queue.length) {
            queue = this.resizeDecreaseQueue();
            queue[idx] = value;
         } else {
            queue[idx] = value;
         }
      }

      private final void performIncrease() {
         long[] queue = this.increaseQueue;
         int queueReadIndex = 0;
         int queueLength = this.increaseQueueInitialLength;
         this.increaseQueueInitialLength = 0;
         int decodeOffsetX = -this.encodeOffsetX;
         int decodeOffsetZ = -this.encodeOffsetZ;
         int encodeOffset = this.coordinateOffset;
         int sectionOffset = this.sectionIndexOffset;
         Long2ByteLinkedOpenHashMap updatedPositions = this.updatedPositions;

         while (true) {
            int posX;
            int posZ;
            int propagatedLevel;
            int propagateDirectionBitset;
            while (true) {
               if (queueReadIndex >= queueLength) {
                  return;
               }

               long queueValue = queue[queueReadIndex++];
               posX = ((int)queueValue & 511) + decodeOffsetX;
               posZ = ((int)queueValue >>> 9 & 511) + decodeOffsetZ;
               propagatedLevel = (int)queueValue >>> 18 & 63;
               propagateDirectionBitset = (int)(queueValue >>> 24) & 65535;
               if ((queueValue & Long.MIN_VALUE) != 0L) {
                  if (this.getLevel(posX, posZ) != propagatedLevel) {
                     continue;
                  }
                  break;
               }

               if ((queueValue & 4611686018427387904L) != 0L) {
                  this.setLevel(posX, posZ, propagatedLevel);
               }
               break;
            }

            long currentPropagation = -235802113L;
            int toPropagate = propagatedLevel - 1;
            int l = 0;

            for (int len = Integer.bitCount(propagateDirectionBitset); l < len; l++) {
               int set = Integer.numberOfTrailingZeros(propagateDirectionBitset);
               int tailingBit = -propagateDirectionBitset & propagateDirectionBitset;
               propagateDirectionBitset ^= tailingBit;
               int pDecodeX = set & 3;
               int pDecodeZ = set >>> 2 & 3;
               int offX = posX - 1 + pDecodeX;
               int offZ = posZ - 1 + pDecodeZ;
               int sectionIndex = (offX >> 6) + (offZ >> 6) * 5 + sectionOffset;
               int localIndex = offX & 63 | (offZ & 63) << 6;
               int start = pDecodeX | pDecodeZ << 3;
               long bitsetLine1 = currentPropagation & 7L << start;
               long bitsetLine2 = currentPropagation & 7L << start + 8;
               long bitsetLine3 = currentPropagation & 7L << start + 16;
               currentPropagation ^= bitsetLine1 | bitsetLine2 | bitsetLine3;
               ThreadedTicketLevelPropagator.Section section = this.sections[sectionIndex];
               short currentStoredLevel = section.levels[localIndex];
               int currentLevel = currentStoredLevel & 255;
               if (currentLevel < toPropagate) {
                  section.levels[localIndex] = (short)(currentStoredLevel & -256 | toPropagate & 0xFF);
                  updatedPositions.putAndMoveToLast(CoordinateUtils.getChunkKey(offX, offZ), (byte)toPropagate);
                  if (toPropagate > 1) {
                     long childPropagation = bitsetLine1 >>> start << 24 | bitsetLine2 >>> start + 8 << 28 | bitsetLine3 >>> start + 16 << 32;
                     if (queueLength >= queue.length) {
                        queue = this.resizeIncreaseQueue();
                     }

                     queue[queueLength++] = offX + (offZ << 9) + encodeOffset & 262143L | (toPropagate & 63L) << 18 | childPropagation;
                  }
               }
            }
         }
      }

      private final void performDecrease() {
         long[] queue = this.decreaseQueue;
         long[] increaseQueue = this.increaseQueue;
         int queueReadIndex = 0;
         int queueLength = this.decreaseQueueInitialLength;
         this.decreaseQueueInitialLength = 0;
         int increaseQueueLength = this.increaseQueueInitialLength;
         int decodeOffsetX = -this.encodeOffsetX;
         int decodeOffsetZ = -this.encodeOffsetZ;
         int encodeOffset = this.coordinateOffset;
         int sectionOffset = this.sectionIndexOffset;
         Long2ByteLinkedOpenHashMap updatedPositions = this.updatedPositions;

         while (queueReadIndex < queueLength) {
            long queueValue = queue[queueReadIndex++];
            int posX = ((int)queueValue & 511) + decodeOffsetX;
            int posZ = ((int)queueValue >>> 9 & 511) + decodeOffsetZ;
            int propagatedLevel = (int)queueValue >>> 18 & 63;
            int propagateDirectionBitset = (int)(queueValue >>> 24) & 65535;
            long currentPropagation = -235802113L;
            int toPropagate = propagatedLevel - 1;
            int l = 0;

            for (int len = Integer.bitCount(propagateDirectionBitset); l < len; l++) {
               int set = Integer.numberOfTrailingZeros(propagateDirectionBitset);
               int tailingBit = -propagateDirectionBitset & propagateDirectionBitset;
               propagateDirectionBitset ^= tailingBit;
               int pDecodeX = set & 3;
               int pDecodeZ = set >>> 2 & 3;
               int offX = posX - 1 + pDecodeX;
               int offZ = posZ - 1 + pDecodeZ;
               int sectionIndex = (offX >> 6) + (offZ >> 6) * 5 + sectionOffset;
               int localIndex = offX & 63 | (offZ & 63) << 6;
               int start = pDecodeX | pDecodeZ << 3;
               long bitsetLine1 = currentPropagation & 7L << start;
               long bitsetLine2 = currentPropagation & 7L << start + 8;
               long bitsetLine3 = currentPropagation & 7L << start + 16;
               ThreadedTicketLevelPropagator.Section section = this.sections[sectionIndex];
               short currentStoredLevel = section.levels[localIndex];
               int currentLevel = currentStoredLevel & 255;
               int sourceLevel = currentStoredLevel >>> 8 & 0xFF;
               if (currentLevel != 0) {
                  if (currentLevel > toPropagate) {
                     if (increaseQueueLength >= increaseQueue.length) {
                        increaseQueue = this.resizeIncreaseQueue();
                     }

                     increaseQueue[increaseQueueLength++] = offX + (offZ << 9) + encodeOffset & 262143L | (currentLevel & 63L) << 18 | -9223372005330386944L;
                  } else {
                     section.levels[localIndex] = (short)(currentStoredLevel & -256);
                     updatedPositions.putAndMoveToLast(CoordinateUtils.getChunkKey(offX, offZ), (byte)0);
                     if (sourceLevel != 0) {
                        if (increaseQueueLength >= increaseQueue.length) {
                           increaseQueue = this.resizeIncreaseQueue();
                        }

                        increaseQueue[increaseQueueLength++] = offX + (offZ << 9) + encodeOffset & 262143L | (sourceLevel & 63L) << 18 | 4611686049951776768L;
                     }

                     long childPropagation = bitsetLine1 >>> start << 24 | bitsetLine2 >>> start + 8 << 28 | bitsetLine3 >>> start + 16 << 32;
                     if (queueLength >= queue.length) {
                        queue = this.resizeDecreaseQueue();
                     }

                     queue[queueLength++] = offX + (offZ << 9) + encodeOffset & 262143L | (toPropagate & 63L) << 18 | 31524388864L;
                  }
               }
            }
         }

         this.increaseQueueInitialLength = increaseQueueLength;
         this.performIncrease();
      }
   }

   private static final class Section {
      private final short[] levels = new short[4096];
      private final ShortOpenHashSet sources = new ShortOpenHashSet();
      private static final byte NO_QUEUED_UPDATE = -1;
      private final Short2ByteLinkedOpenHashMap queuedSources = new Short2ByteLinkedOpenHashMap();
      private int oneRadNeighboursWithSources;
      public final int sectionX;
      public final int sectionZ;

      public Section(int sectionX, int sectionZ) {
         this.queuedSources.defaultReturnValue((byte)-1);
         this.oneRadNeighboursWithSources = 0;
         this.sectionX = sectionX;
         this.sectionZ = sectionZ;
      }

      public boolean isZero() {
         for (short val : this.levels) {
            if (val != 0) {
               return false;
            }
         }

         return true;
      }

      @Override
      public String toString() {
         StringBuilder ret = new StringBuilder();

         for (int x = 0; x < 64; x++) {
            ret.append("levels x=").append(x).append("\n");

            for (int z = 0; z < 64; z++) {
               short v = this.levels[x | z << 6];
               ret.append(v & 255).append(".");
            }

            ret.append("\n");
            ret.append("sources x=").append(x).append("\n");

            for (int z = 0; z < 64; z++) {
               short v = this.levels[x | z << 6];
               ret.append(v >>> 8 & 0xFF).append(".");
            }

            ret.append("\n\n");
         }

         return ret.toString();
      }
   }

   private static final class UpdateQueue {
      private volatile ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode head;
      private volatile ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode tail;
      private static final VarHandle HEAD_HANDLE = ConcurrentUtil.getVarHandle(
         ThreadedTicketLevelPropagator.UpdateQueue.class, "head", ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class
      );
      private static final VarHandle TAIL_HANDLE = ConcurrentUtil.getVarHandle(
         ThreadedTicketLevelPropagator.UpdateQueue.class, "tail", ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class
      );

      private final void setHeadPlain(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode newHead) {
         HEAD_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)newHead);
      }

      private final void setHeadOpaque(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode newHead) {
         HEAD_HANDLE.setOpaque((ThreadedTicketLevelPropagator.UpdateQueue)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)newHead);
      }

      private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getHeadPlain() {
         return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)HEAD_HANDLE.get((ThreadedTicketLevelPropagator.UpdateQueue)this);
      }

      private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getHeadOpaque() {
         return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)HEAD_HANDLE.getOpaque((ThreadedTicketLevelPropagator.UpdateQueue)this);
      }

      private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getHeadAcquire() {
         return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)HEAD_HANDLE.getAcquire((ThreadedTicketLevelPropagator.UpdateQueue)this);
      }

      private final void setTailPlain(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode newTail) {
         TAIL_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)newTail);
      }

      private final void setTailOpaque(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode newTail) {
         TAIL_HANDLE.setOpaque((ThreadedTicketLevelPropagator.UpdateQueue)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)newTail);
      }

      private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getTailPlain() {
         return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)TAIL_HANDLE.get((ThreadedTicketLevelPropagator.UpdateQueue)this);
      }

      private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getTailOpaque() {
         return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)TAIL_HANDLE.getOpaque((ThreadedTicketLevelPropagator.UpdateQueue)this);
      }

      public UpdateQueue() {
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode dummy = new ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode(null, null);
         dummy.order = -1L;
         dummy.preventAdds();
         this.setHeadPlain(dummy);
         this.setTailPlain(dummy);
      }

      public boolean isEmpty() {
         return this.peek() == null;
      }

      public boolean hasRemainingUpdates(long maxUpdate) {
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node = this.peek();
         return node != null && node.order <= maxUpdate;
      }

      public long getLastOrder() {
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode tail = this.getTailOpaque();
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode curr = tail;

         while (true) {
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next = curr.getNextVolatile();
            if (next == null) {
               if (this.getTailOpaque() == tail && curr != tail) {
                  this.setTailOpaque(curr);
               }

               return curr.order;
            }

            curr = next;
         }
      }

      private static void await(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node) {
         Thread currThread = Thread.currentThread();
         node.add(currThread);

         while (node.getSectionVolatile() != null) {
            LockSupport.park();
         }
      }

      public ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode acquireNextOrWait(long maxOrder) {
         List<ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode> blocking = new ArrayList<>();

         label42:
         for (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode curr = this.peek();
            curr != null && curr.order <= maxOrder;
            curr = curr.getNextVolatile()
         ) {
            if (curr.getSectionVolatile() != null) {
               if (curr.getUpdatingVolatile()) {
                  blocking.add(curr);
               } else {
                  int i = 0;

                  for (int len = blocking.size(); i < len; i++) {
                     ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node = blocking.get(i);
                     if (node.intersects(curr)) {
                        continue label42;
                     }
                  }

                  if (!curr.getAndSetUpdatingVolatile(true)) {
                     return curr;
                  }

                  blocking.add(curr);
               }
            }
         }

         if (!blocking.isEmpty()) {
            await(blocking.get(0));
         }

         return null;
      }

      public ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode peek() {
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode head = this.getHeadOpaque();
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode curr = head;

         while (true) {
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next = curr.getNextVolatile();
            ThreadedTicketLevelPropagator.Section element = curr.getSectionVolatile();
            if (element != null) {
               if (this.getHeadOpaque() == head && curr != head) {
                  this.setHeadOpaque(curr);
               }

               return curr;
            }

            if (next == null) {
               if (this.getHeadOpaque() == head && curr != head) {
                  this.setHeadOpaque(curr);
               }

               return null;
            }

            curr = next;
         }
      }

      public void remove(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node) {
         node.setSectionVolatile(null);
         this.peek();

         Thread unpark;
         while ((unpark = node.poll()) != null) {
            LockSupport.unpark(unpark);
         }
      }

      public void append(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode node) {
         int failures = 0;
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode currTail = this.getTailOpaque();
         ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode curr = currTail;

         while (true) {
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next = curr.getNextVolatile();

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }

            if (next == null) {
               node.order = curr.order + 1L;
               ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode compared = curr.compareExchangeNextVolatile(null, node);
               if (compared == null) {
                  if (this.getTailOpaque() == currTail) {
                     this.setTailOpaque(node);
                  }

                  return;
               }

               failures++;
               curr = compared;
            } else if (curr == currTail) {
               curr = next;
            } else if (currTail == (currTail = this.getTailOpaque())) {
               curr = next;
            } else {
               curr = currTail;
            }
         }
      }

      private static final class UpdateQueueNode extends MultiThreadedQueue<Thread> {
         private final int sectionX;
         private final int sectionZ;
         private long order;
         private volatile ThreadedTicketLevelPropagator.Section section;
         private volatile ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next;
         private volatile boolean updating;
         private static final VarHandle SECTION_HANDLE = ConcurrentUtil.getVarHandle(
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class, "section", ThreadedTicketLevelPropagator.Section.class
         );
         private static final VarHandle NEXT_HANDLE = ConcurrentUtil.getVarHandle(
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class, "next", ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class
         );
         private static final VarHandle UPDATING_HANDLE = ConcurrentUtil.getVarHandle(
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode.class, "updating", boolean.class
         );

         public UpdateQueueNode(ThreadedTicketLevelPropagator.Section section, ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next) {
            if (section == null) {
               this.sectionX = this.sectionZ = 0;
            } else {
               this.sectionX = section.sectionX;
               this.sectionZ = section.sectionZ;
            }

            SECTION_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.Section)section);
            NEXT_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)next);
         }

         public boolean intersects(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode other) {
            int dist = Math.max(Math.abs(this.sectionX - other.sectionX), Math.abs(this.sectionZ - other.sectionZ));
            return dist <= 1 + (ThreadedTicketLevelPropagator.getMaxSchedulingRadius() + 63 >> 6);
         }

         private final ThreadedTicketLevelPropagator.Section getSectionPlain() {
            return (ThreadedTicketLevelPropagator.Section)SECTION_HANDLE.get((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this);
         }

         private final ThreadedTicketLevelPropagator.Section getSectionVolatile() {
            return (ThreadedTicketLevelPropagator.Section)SECTION_HANDLE.getVolatile((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this);
         }

         private final void setSectionPlain(ThreadedTicketLevelPropagator.Section update) {
            SECTION_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.Section)update);
         }

         private final void setSectionOpaque(ThreadedTicketLevelPropagator.Section update) {
            SECTION_HANDLE.setOpaque((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.Section)update);
         }

         private final void setSectionVolatile(ThreadedTicketLevelPropagator.Section update) {
            SECTION_HANDLE.setVolatile((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.Section)update);
         }

         private final ThreadedTicketLevelPropagator.Section getAndSetSectionVolatile(ThreadedTicketLevelPropagator.Section update) {
            return (ThreadedTicketLevelPropagator.Section)SECTION_HANDLE.getAndSet(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.Section)update
            );
         }

         private final ThreadedTicketLevelPropagator.Section compareExchangeSectionVolatile(
            ThreadedTicketLevelPropagator.Section expect, ThreadedTicketLevelPropagator.Section update
         ) {
            return (ThreadedTicketLevelPropagator.Section)SECTION_HANDLE.compareAndExchange(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this,
               (ThreadedTicketLevelPropagator.Section)expect,
               (ThreadedTicketLevelPropagator.Section)update
            );
         }

         private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getNextPlain() {
            return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)NEXT_HANDLE.get((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this);
         }

         private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getNextOpaque() {
            return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)NEXT_HANDLE.getOpaque(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this
            );
         }

         private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getNextAcquire() {
            return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)NEXT_HANDLE.getAcquire(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this
            );
         }

         private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode getNextVolatile() {
            return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)NEXT_HANDLE.getVolatile(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this
            );
         }

         private final void setNextPlain(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next) {
            NEXT_HANDLE.set((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)next);
         }

         private final void setNextVolatile(ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode next) {
            NEXT_HANDLE.setVolatile(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)next
            );
         }

         private final ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode compareExchangeNextVolatile(
            ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode expect, ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode set
         ) {
            return (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)NEXT_HANDLE.compareAndExchange(
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this,
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)expect,
               (ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)set
            );
         }

         private final boolean getUpdatingVolatile() {
            return (boolean)UPDATING_HANDLE.getVolatile((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this);
         }

         private final boolean getAndSetUpdatingVolatile(boolean value) {
            return (boolean)UPDATING_HANDLE.getAndSet((ThreadedTicketLevelPropagator.UpdateQueue.UpdateQueueNode)this, (boolean)value);
         }
      }
   }
}
