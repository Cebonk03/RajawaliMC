package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import net.minecraft.world.level.lighting.LevelLightEngine;

public final class StarLightInterface {
   public static final TicketType CHUNK_WORK_TICKET = ChunkSystemTicketType.create("starlight:chunk_work_ticket", Long::compareTo);
   public static final int LIGHT_TICKET_LEVEL = ChunkLevel.byStatus(ChunkStatus.LIGHT);
   public final Level world;
   public final LightChunkGetter lightAccess;
   private static final ThreadLocal<SkyStarLightEngine> SKY_PROPAGATOR = new ThreadLocal<>();
   private static final ThreadLocal<BlockStarLightEngine> BLOCK_PROPAGATOR = new ThreadLocal<>();
   private final StarLightInterface.LightQueue lightQueue;
   private final LayerLightEventListener skyReader;
   private final LayerLightEventListener blockReader;
   private final boolean isClientSide;
   public final int minSection;
   public final int maxSection;
   public final int minLightSection;
   public final int maxLightSection;
   public final LevelLightEngine lightEngine;
   private final boolean hasBlockLight;
   private final boolean hasSkyLight;

   public StarLightInterface(LightChunkGetter lightAccess, boolean hasSkyLight, boolean hasBlockLight, LevelLightEngine lightEngine) {
      this.lightAccess = lightAccess;
      this.world = lightAccess == null ? null : (Level)lightAccess.getLevel();
      this.isClientSide = !(this.world instanceof ServerLevel);
      if (this.world == null) {
         this.minSection = -4;
         this.maxSection = 19;
         this.minLightSection = -5;
         this.maxLightSection = 20;
      } else {
         this.minSection = WorldUtil.getMinSection(this.world);
         this.maxSection = WorldUtil.getMaxSection(this.world);
         this.minLightSection = WorldUtil.getMinLightSection(this.world);
         this.maxLightSection = WorldUtil.getMaxLightSection(this.world);
      }

      if (this.world instanceof ServerLevel) {
         this.lightQueue = new StarLightInterface.ServerLightQueue(this);
      } else {
         this.lightQueue = new StarLightInterface.ClientLightQueue(this);
      }

      this.lightEngine = lightEngine;
      this.hasBlockLight = hasBlockLight;
      this.hasSkyLight = hasSkyLight;
      this.skyReader = !hasSkyLight
         ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE
         : new LayerLightEventListener() {
            @Override
            public void checkBlock(BlockPos blockPos) {
               StarLightInterface.this.lightEngine.checkBlock(blockPos.immutable());
            }

            @Override
            public void propagateLightSources(ChunkPos chunkPos) {
               throw new UnsupportedOperationException();
            }

            @Override
            public boolean hasLightWork() {
               return StarLightInterface.this.hasUpdates();
            }

            @Override
            public int runLightUpdates() {
               throw new UnsupportedOperationException();
            }

            @Override
            public void setLightEnabled(ChunkPos chunkPos, boolean bl) {
               throw new UnsupportedOperationException();
            }

            @Override
            public DataLayer getDataLayerData(SectionPos pos) {
               ChunkAccess chunk = StarLightInterface.this.getAnyChunkNow(pos.getX(), pos.getZ());
               if (chunk != null && (StarLightInterface.this.isClientSide || chunk.isLightCorrect()) && chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)
                  )
                {
                  int sectionY = pos.getY();
                  if (sectionY > StarLightInterface.this.maxLightSection || sectionY < StarLightInterface.this.minLightSection) {
                     return null;
                  } else {
                     return chunk.starlight$getSkyEmptinessMap() == null
                        ? null
                        : chunk.starlight$getSkyNibbles()[sectionY - StarLightInterface.this.minLightSection].toVanillaNibble();
                  }
               } else {
                  return null;
               }
            }

            @Override
            public int getLightValue(BlockPos blockPos) {
               return StarLightInterface.this.getSkyLightValue(blockPos, StarLightInterface.this.getAnyChunkNow(blockPos.getX() >> 4, blockPos.getZ() >> 4));
            }

            @Override
            public void updateSectionStatus(SectionPos pos, boolean notReady) {
               StarLightInterface.this.sectionChange(pos, notReady);
            }
         };
      this.blockReader = !hasBlockLight
         ? LayerLightEventListener.DummyLightLayerEventListener.INSTANCE
         : new LayerLightEventListener() {
            @Override
            public void checkBlock(BlockPos blockPos) {
               StarLightInterface.this.lightEngine.checkBlock(blockPos.immutable());
            }

            @Override
            public void propagateLightSources(ChunkPos chunkPos) {
               throw new UnsupportedOperationException();
            }

            @Override
            public boolean hasLightWork() {
               return StarLightInterface.this.hasUpdates();
            }

            @Override
            public int runLightUpdates() {
               throw new UnsupportedOperationException();
            }

            @Override
            public void setLightEnabled(ChunkPos chunkPos, boolean bl) {
               throw new UnsupportedOperationException();
            }

            @Override
            public DataLayer getDataLayerData(SectionPos pos) {
               ChunkAccess chunk = StarLightInterface.this.getAnyChunkNow(pos.getX(), pos.getZ());
               return chunk != null && pos.getY() >= StarLightInterface.this.minLightSection && pos.getY() <= StarLightInterface.this.maxLightSection
                  ? chunk.starlight$getBlockNibbles()[pos.getY() - StarLightInterface.this.minLightSection].toVanillaNibble()
                  : null;
            }

            @Override
            public int getLightValue(BlockPos blockPos) {
               return StarLightInterface.this.getBlockLightValue(blockPos, StarLightInterface.this.getAnyChunkNow(blockPos.getX() >> 4, blockPos.getZ() >> 4));
            }

            @Override
            public void updateSectionStatus(SectionPos pos, boolean notReady) {
               StarLightInterface.this.sectionChange(pos, notReady);
            }
         };
   }

   public StarLightInterface.ClientLightQueue getClientLightQueue() {
      return this.lightQueue instanceof StarLightInterface.ClientLightQueue clientLightQueue ? clientLightQueue : null;
   }

   public StarLightInterface.ServerLightQueue getServerLightQueue() {
      return this.lightQueue instanceof StarLightInterface.ServerLightQueue serverLightQueue ? serverLightQueue : null;
   }

   public boolean hasSkyLight() {
      return this.hasSkyLight;
   }

   public boolean hasBlockLight() {
      return this.hasBlockLight;
   }

   public int getSkyLightValue(BlockPos blockPos, ChunkAccess chunk) {
      if (!this.hasSkyLight) {
         return 0;
      }

      int x = blockPos.getX();
      int y = blockPos.getY();
      int z = blockPos.getZ();
      int minSection = this.minSection;
      int maxSection = this.maxSection;
      int minLightSection = this.minLightSection;
      int maxLightSection = this.maxLightSection;
      if (chunk != null && (this.isClientSide || chunk.isLightCorrect()) && chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
         int sectionY = y >> 4;
         if (sectionY > maxLightSection) {
            return 15;
         }

         if (sectionY < minLightSection) {
            sectionY = minLightSection;
            y = sectionY << 4;
         }

         SWMRNibbleArray[] nibbles = chunk.starlight$getSkyNibbles();
         SWMRNibbleArray immediate = nibbles[sectionY - minLightSection];
         if (!immediate.isNullNibbleVisible()) {
            return immediate.getVisible(x, y, z);
         }

         boolean[] emptinessMap = chunk.starlight$getSkyEmptinessMap();
         if (emptinessMap == null) {
            return 15;
         }

         int lowestY = minLightSection - 1;

         for (int currY = maxSection; currY >= minSection; currY--) {
            if (!emptinessMap[currY - minSection]) {
               lowestY = currY;
               break;
            }
         }

         if (sectionY > lowestY) {
            return 15;
         }

         for (int currY = sectionY + 1; currY <= maxLightSection; currY++) {
            SWMRNibbleArray nibble = nibbles[currY - minLightSection];
            if (!nibble.isNullNibbleVisible()) {
               return nibble.getVisible(x, 0, z);
            }
         }

         return 15;
      } else {
         return 15;
      }
   }

   public int getBlockLightValue(BlockPos blockPos, ChunkAccess chunk) {
      if (!this.hasBlockLight) {
         return 0;
      }

      int y = blockPos.getY();
      int cy = y >> 4;
      int minLightSection = this.minLightSection;
      int maxLightSection = this.maxLightSection;
      if (cy < minLightSection || cy > maxLightSection) {
         return 0;
      }

      if (chunk == null) {
         return 0;
      }

      SWMRNibbleArray nibble = chunk.starlight$getBlockNibbles()[cy - minLightSection];
      return nibble.getVisible(blockPos.getX(), y, blockPos.getZ());
   }

   public int getRawBrightness(BlockPos pos, int ambientDarkness) {
      ChunkAccess chunk = this.getAnyChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
      int sky = this.getSkyLightValue(pos, chunk) - ambientDarkness;
      if (sky == 15) {
         return 15;
      }

      int block = this.getBlockLightValue(pos, chunk);
      return Math.max(sky, block);
   }

   public int getRawBrightness(BlockPos pos, ChunkAccess chunk, int ambientDarkness) {
      int sky = this.getSkyLightValue(pos, chunk) - ambientDarkness;
      if (sky == 15) {
         return 15;
      }

      int block = this.getBlockLightValue(pos, chunk);
      return Math.max(sky, block);
   }

   public LayerLightEventListener getSkyReader() {
      return this.skyReader;
   }

   public LayerLightEventListener getBlockReader() {
      return this.blockReader;
   }

   public boolean isClientSide() {
      return this.isClientSide;
   }

   public ChunkAccess getAnyChunkNow(int chunkX, int chunkZ) {
      return this.world == null ? null : this.world.moonrise$getAnyChunkIfLoaded(chunkX, chunkZ);
   }

   public boolean hasUpdates() {
      return !this.lightQueue.isEmpty();
   }

   public Level getWorld() {
      return this.world;
   }

   public LightChunkGetter getLightAccess() {
      return this.lightAccess;
   }

   public SkyStarLightEngine getSkyLightEngine() {
      if (this.hasSkyLight && this.world != null) {
         SkyStarLightEngine ret = SKY_PROPAGATOR.get();
         SKY_PROPAGATOR.set(null);
         if (ret == null) {
            ret = new SkyStarLightEngine();
         }

         ret.setWorld(this.world);
         return ret;
      } else {
         return null;
      }
   }

   public void releaseSkyLightEngine(SkyStarLightEngine engine) {
      if (engine != null) {
         engine.setWorld(null);
      }

      if (this.hasSkyLight && this.world != null && SKY_PROPAGATOR.get() == null) {
         SKY_PROPAGATOR.set(engine);
      }
   }

   public BlockStarLightEngine getBlockLightEngine() {
      if (this.hasBlockLight && this.world != null) {
         BlockStarLightEngine ret = BLOCK_PROPAGATOR.get();
         BLOCK_PROPAGATOR.set(null);
         if (ret == null) {
            ret = new BlockStarLightEngine();
         }

         ret.setWorld(this.world);
         return ret;
      } else {
         return null;
      }
   }

   public void releaseBlockLightEngine(BlockStarLightEngine engine) {
      if (engine != null) {
         engine.setWorld(null);
      }

      if (this.hasBlockLight && this.world != null && BLOCK_PROPAGATOR.get() == null) {
         BLOCK_PROPAGATOR.set(engine);
      }
   }

   public StarLightInterface.LightQueue.ChunkTasks blockChange(BlockPos pos) {
      return this.world != null && pos.getY() >= WorldUtil.getMinBlockY(this.world) && pos.getY() <= WorldUtil.getMaxBlockY(this.world)
         ? this.lightQueue.queueBlockChange(pos)
         : null;
   }

   public StarLightInterface.LightQueue.ChunkTasks sectionChange(SectionPos pos, boolean newEmptyValue) {
      return this.world == null ? null : this.lightQueue.queueSectionChange(pos, newEmptyValue);
   }

   public void forceLoadInChunk(ChunkAccess chunk, Boolean[] emptySections) {
      SkyStarLightEngine skyEngine = this.getSkyLightEngine();
      BlockStarLightEngine blockEngine = this.getBlockLightEngine();

      try {
         if (skyEngine != null) {
            skyEngine.forceHandleEmptySectionChanges(this.lightAccess, chunk, emptySections);
         }

         if (blockEngine != null) {
            blockEngine.forceHandleEmptySectionChanges(this.lightAccess, chunk, emptySections);
         }
      } finally {
         this.releaseSkyLightEngine(skyEngine);
         this.releaseBlockLightEngine(blockEngine);
      }
   }

   public void loadInChunk(int chunkX, int chunkZ, Boolean[] emptySections) {
      SkyStarLightEngine skyEngine = this.getSkyLightEngine();
      BlockStarLightEngine blockEngine = this.getBlockLightEngine();

      try {
         if (skyEngine != null) {
            skyEngine.handleEmptySectionChanges(this.lightAccess, chunkX, chunkZ, emptySections);
         }

         if (blockEngine != null) {
            blockEngine.handleEmptySectionChanges(this.lightAccess, chunkX, chunkZ, emptySections);
         }
      } finally {
         this.releaseSkyLightEngine(skyEngine);
         this.releaseBlockLightEngine(blockEngine);
      }
   }

   public void lightChunk(ChunkAccess chunk, Boolean[] emptySections) {
      SkyStarLightEngine skyEngine = this.getSkyLightEngine();
      BlockStarLightEngine blockEngine = this.getBlockLightEngine();

      try {
         if (skyEngine != null) {
            skyEngine.light(this.lightAccess, chunk, emptySections);
         }

         if (blockEngine != null) {
            blockEngine.light(this.lightAccess, chunk, emptySections);
         }
      } finally {
         this.releaseSkyLightEngine(skyEngine);
         this.releaseBlockLightEngine(blockEngine);
      }
   }

   public void relightChunks(Set<ChunkPos> chunks, Consumer<ChunkPos> chunkLightCallback, IntConsumer onComplete) {
      SkyStarLightEngine skyEngine = this.getSkyLightEngine();
      BlockStarLightEngine blockEngine = this.getBlockLightEngine();

      try {
         if (skyEngine != null) {
            skyEngine.relightChunks(this.lightAccess, chunks, blockEngine == null ? chunkLightCallback : null, blockEngine == null ? onComplete : null);
         }

         if (blockEngine != null) {
            blockEngine.relightChunks(this.lightAccess, chunks, chunkLightCallback, onComplete);
         }
      } finally {
         this.releaseSkyLightEngine(skyEngine);
         this.releaseBlockLightEngine(blockEngine);
      }
   }

   public void checkChunkEdges(int chunkX, int chunkZ) {
      this.checkSkyEdges(chunkX, chunkZ);
      this.checkBlockEdges(chunkX, chunkZ);
   }

   public void checkSkyEdges(int chunkX, int chunkZ) {
      SkyStarLightEngine skyEngine = this.getSkyLightEngine();

      try {
         if (skyEngine != null) {
            skyEngine.checkChunkEdges(this.lightAccess, chunkX, chunkZ);
         }
      } finally {
         this.releaseSkyLightEngine(skyEngine);
      }
   }

   public void checkBlockEdges(int chunkX, int chunkZ) {
      BlockStarLightEngine blockEngine = this.getBlockLightEngine();

      try {
         if (blockEngine != null) {
            blockEngine.checkChunkEdges(this.lightAccess, chunkX, chunkZ);
         }
      } finally {
         this.releaseBlockLightEngine(blockEngine);
      }
   }

   public void propagateChanges() {
      if (this.lightQueue instanceof StarLightInterface.ClientLightQueue clientLightQueue) {
         clientLightQueue.drainTasks();
      }
   }

   public static final class ClientLightQueue extends StarLightInterface.LightQueue {
      private final Long2ObjectLinkedOpenHashMap<StarLightInterface.ClientLightQueue.ClientChunkTasks> chunkTasks = new Long2ObjectLinkedOpenHashMap<>();

      public ClientLightQueue(StarLightInterface lightInterface) {
         super(lightInterface);
      }

      @Override
      public synchronized boolean isEmpty() {
         return this.chunkTasks.isEmpty();
      }

      private StarLightInterface.ClientLightQueue.ClientChunkTasks getOrCreate(long key) {
         return this.chunkTasks
            .computeIfAbsent(key, keyInMap -> new StarLightInterface.ClientLightQueue.ClientChunkTasks(keyInMap, super.lightInterface, this));
      }

      public synchronized StarLightInterface.ClientLightQueue.ClientChunkTasks queueBlockChange(BlockPos pos) {
         StarLightInterface.ClientLightQueue.ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
         tasks.addChangedPosition(pos);
         return tasks;
      }

      public synchronized StarLightInterface.ClientLightQueue.ClientChunkTasks queueSectionChange(SectionPos pos, boolean newEmptyValue) {
         StarLightInterface.ClientLightQueue.ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
         tasks.setChangedSection(pos.getY(), newEmptyValue);
         return tasks;
      }

      public synchronized StarLightInterface.ClientLightQueue.ClientChunkTasks queueChunkSkylightEdgeCheck(SectionPos pos, ShortCollection sections) {
         StarLightInterface.ClientLightQueue.ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
         tasks.addEdgeChecksSky(sections);
         return tasks;
      }

      public synchronized StarLightInterface.ClientLightQueue.ClientChunkTasks queueChunkBlocklightEdgeCheck(SectionPos pos, ShortCollection sections) {
         StarLightInterface.ClientLightQueue.ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
         tasks.addEdgeChecksBlock(sections);
         return tasks;
      }

      public synchronized StarLightInterface.ClientLightQueue.ClientChunkTasks removeFirstTask() {
         return this.chunkTasks.isEmpty() ? null : this.chunkTasks.removeFirst();
      }

      public void drainTasks() {
         StarLightInterface.ClientLightQueue.ClientChunkTasks task;
         while ((task = this.removeFirstTask()) != null) {
            task.runTasks();
         }
      }

      public static final class ClientChunkTasks extends StarLightInterface.LightQueue.ChunkTasks {
         public ClientChunkTasks(long chunkCoordinate, StarLightInterface lightEngine, StarLightInterface.ClientLightQueue queue) {
            super(chunkCoordinate, lightEngine, queue);
         }

         @Override
         public void run() {
            this.runTasks();
         }
      }
   }

   public abstract static class LightQueue {
      protected final StarLightInterface lightInterface;

      public LightQueue(StarLightInterface lightInterface) {
         this.lightInterface = lightInterface;
      }

      public abstract boolean isEmpty();

      public abstract StarLightInterface.LightQueue.ChunkTasks queueBlockChange(BlockPos var1);

      public abstract StarLightInterface.LightQueue.ChunkTasks queueSectionChange(SectionPos var1, boolean var2);

      public abstract StarLightInterface.LightQueue.ChunkTasks queueChunkSkylightEdgeCheck(SectionPos var1, ShortCollection var2);

      public abstract StarLightInterface.LightQueue.ChunkTasks queueChunkBlocklightEdgeCheck(SectionPos var1, ShortCollection var2);

      public abstract static class ChunkTasks implements Runnable {
         public final long chunkCoordinate;
         protected final StarLightInterface lightEngine;
         protected final StarLightInterface.LightQueue queue;
         protected final MultiThreadedQueue<Runnable> onComplete = new MultiThreadedQueue<>();
         protected final Set<BlockPos> changedPositions = new HashSet<>();
         protected Boolean[] changedSectionSet;
         protected ShortOpenHashSet queuedEdgeChecksSky;
         protected ShortOpenHashSet queuedEdgeChecksBlock;
         protected List<BooleanSupplier> lightTasks;

         public ChunkTasks(long chunkCoordinate, StarLightInterface lightEngine, StarLightInterface.LightQueue queue) {
            this.chunkCoordinate = chunkCoordinate;
            this.lightEngine = lightEngine;
            this.queue = queue;
         }

         @Override
         public abstract void run();

         public void queueOrRunTask(Runnable run) {
            if (!this.onComplete.add(run)) {
               run.run();
            }
         }

         protected void addChangedPosition(BlockPos pos) {
            this.changedPositions.add(pos.immutable());
         }

         protected void setChangedSection(int y, Boolean newEmptyValue) {
            if (this.changedSectionSet == null) {
               this.changedSectionSet = new Boolean[this.lightEngine.maxSection - this.lightEngine.minSection + 1];
            }

            this.changedSectionSet[y - this.lightEngine.minSection] = newEmptyValue;
         }

         protected void addLightTask(BooleanSupplier lightTask) {
            if (this.lightTasks == null) {
               this.lightTasks = new ArrayList<>();
            }

            this.lightTasks.add(lightTask);
         }

         protected void addEdgeChecksSky(ShortCollection values) {
            if (this.queuedEdgeChecksSky == null) {
               this.queuedEdgeChecksSky = new ShortOpenHashSet(Math.max(8, values.size()));
            }

            this.queuedEdgeChecksSky.addAll(values);
         }

         protected void addEdgeChecksBlock(ShortCollection values) {
            if (this.queuedEdgeChecksBlock == null) {
               this.queuedEdgeChecksBlock = new ShortOpenHashSet(Math.max(8, values.size()));
            }

            this.queuedEdgeChecksBlock.addAll(values);
         }

         protected final void runTasks() {
            boolean litChunk = false;
            if (this.lightTasks != null) {
               for (BooleanSupplier run : this.lightTasks) {
                  if (run.getAsBoolean()) {
                     litChunk = true;
                     break;
                  }
               }
            }

            if (!litChunk) {
               SkyStarLightEngine skyEngine = this.lightEngine.getSkyLightEngine();
               BlockStarLightEngine blockEngine = this.lightEngine.getBlockLightEngine();

               try {
                  long coordinate = this.chunkCoordinate;
                  int chunkX = CoordinateUtils.getChunkX(coordinate);
                  int chunkZ = CoordinateUtils.getChunkZ(coordinate);
                  Set<BlockPos> positions = this.changedPositions;
                  Boolean[] sectionChanges = this.changedSectionSet;
                  if (skyEngine != null && (!positions.isEmpty() || sectionChanges != null)) {
                     skyEngine.blocksChangedInChunk(this.lightEngine.getLightAccess(), chunkX, chunkZ, positions, sectionChanges);
                  }

                  if (blockEngine != null && (!positions.isEmpty() || sectionChanges != null)) {
                     blockEngine.blocksChangedInChunk(this.lightEngine.getLightAccess(), chunkX, chunkZ, positions, sectionChanges);
                  }

                  if (skyEngine != null && this.queuedEdgeChecksSky != null) {
                     skyEngine.checkChunkEdges(this.lightEngine.getLightAccess(), chunkX, chunkZ, this.queuedEdgeChecksSky);
                  }

                  if (blockEngine != null && this.queuedEdgeChecksBlock != null) {
                     blockEngine.checkChunkEdges(this.lightEngine.getLightAccess(), chunkX, chunkZ, this.queuedEdgeChecksBlock);
                  }
               } finally {
                  this.lightEngine.releaseSkyLightEngine(skyEngine);
                  this.lightEngine.releaseBlockLightEngine(blockEngine);
               }
            }

            Runnable run;
            while ((run = this.onComplete.pollOrBlockAdds()) != null) {
               run.run();
            }
         }
      }
   }

   public static final class ServerLightQueue extends StarLightInterface.LightQueue {
      private final ConcurrentLong2ReferenceChainedHashTable<StarLightInterface.ServerLightQueue.ServerChunkTasks> chunkTasks = new ConcurrentLong2ReferenceChainedHashTable<>();

      public ServerLightQueue(StarLightInterface lightInterface) {
         super(lightInterface);
      }

      public void lowerPriority(int chunkX, int chunkZ, Priority priority) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
         if (task != null) {
            task.lowerPriority(priority);
         }
      }

      public void setPriority(int chunkX, int chunkZ, Priority priority) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
         if (task != null) {
            task.setPriority(priority);
         }
      }

      public void raisePriority(int chunkX, int chunkZ, Priority priority) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
         if (task != null) {
            task.raisePriority(priority);
         }
      }

      public Priority getPriority(int chunkX, int chunkZ) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
         return task != null ? task.getPriority() : Priority.COMPLETING;
      }

      @Override
      public boolean isEmpty() {
         return this.chunkTasks.isEmpty();
      }

      public StarLightInterface.ServerLightQueue.ServerChunkTasks queueBlockChange(BlockPos pos) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (keyInMap, valueInMap) -> {
            if (valueInMap == null) {
               valueInMap = new StarLightInterface.ServerLightQueue.ServerChunkTasks(keyInMap, super.lightInterface, this);
            }

            valueInMap.addChangedPosition(pos);
            return (StarLightInterface.ServerLightQueue.ServerChunkTasks)valueInMap;
         });
         ret.schedule();
         return ret;
      }

      public StarLightInterface.ServerLightQueue.ServerChunkTasks queueSectionChange(SectionPos pos, boolean newEmptyValue) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (keyInMap, valueInMap) -> {
            if (valueInMap == null) {
               valueInMap = new StarLightInterface.ServerLightQueue.ServerChunkTasks(keyInMap, super.lightInterface, this);
            }

            valueInMap.setChangedSection(pos.getY(), newEmptyValue);
            return (StarLightInterface.ServerLightQueue.ServerChunkTasks)valueInMap;
         });
         ret.schedule();
         return ret;
      }

      public StarLightInterface.ServerLightQueue.ServerChunkTasks queueChunkLightTask(ChunkPos pos, BooleanSupplier lightTask, Priority priority) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks ret = this.chunkTasks.compute(pos.longKey, (keyInMap, valueInMap) -> {
            if (valueInMap == null) {
               valueInMap = new StarLightInterface.ServerLightQueue.ServerChunkTasks(keyInMap, super.lightInterface, this, priority);
            }

            valueInMap.addLightTask(lightTask);
            return (StarLightInterface.ServerLightQueue.ServerChunkTasks)valueInMap;
         });
         ret.schedule();
         return ret;
      }

      public StarLightInterface.ServerLightQueue.ServerChunkTasks queueChunkSkylightEdgeCheck(SectionPos pos, ShortCollection sections) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (keyInMap, valueInMap) -> {
            if (valueInMap == null) {
               valueInMap = new StarLightInterface.ServerLightQueue.ServerChunkTasks(keyInMap, super.lightInterface, this);
            }

            valueInMap.addEdgeChecksSky(sections);
            return (StarLightInterface.ServerLightQueue.ServerChunkTasks)valueInMap;
         });
         ret.schedule();
         return ret;
      }

      public StarLightInterface.ServerLightQueue.ServerChunkTasks queueChunkBlocklightEdgeCheck(SectionPos pos, ShortCollection sections) {
         StarLightInterface.ServerLightQueue.ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (keyInMap, valueInMap) -> {
            if (valueInMap == null) {
               valueInMap = new StarLightInterface.ServerLightQueue.ServerChunkTasks(keyInMap, super.lightInterface, this);
            }

            valueInMap.addEdgeChecksBlock(sections);
            return (StarLightInterface.ServerLightQueue.ServerChunkTasks)valueInMap;
         });
         ret.schedule();
         return ret;
      }

      public static final class ServerChunkTasks extends StarLightInterface.LightQueue.ChunkTasks {
         private final AtomicBoolean ticketAdded = new AtomicBoolean();
         private final PrioritisedExecutor.PrioritisedTask task;

         public ServerChunkTasks(long chunkCoordinate, StarLightInterface lightEngine, StarLightInterface.ServerLightQueue queue) {
            this(chunkCoordinate, lightEngine, queue, Priority.NORMAL);
         }

         public ServerChunkTasks(long chunkCoordinate, StarLightInterface lightEngine, StarLightInterface.ServerLightQueue queue, Priority priority) {
            super(chunkCoordinate, lightEngine, queue);
            this.task = ((ServerLevel)lightEngine.getWorld())
               .moonrise$getChunkTaskScheduler()
               .radiusAwareScheduler
               .createTask(
                  CoordinateUtils.getChunkX(chunkCoordinate),
                  CoordinateUtils.getChunkZ(chunkCoordinate),
                  ChunkStatus.LIGHT.moonrise$getWriteRadius(),
                  this,
                  priority
               );
         }

         public boolean markTicketAdded() {
            return !this.ticketAdded.get() && !this.ticketAdded.compareAndExchange(false, true);
         }

         public void schedule() {
            this.task.queue();
         }

         public boolean cancel() {
            return this.task.cancel();
         }

         public Priority getPriority() {
            return this.task.getPriority();
         }

         public void lowerPriority(Priority priority) {
            this.task.lowerPriority(priority);
         }

         public void setPriority(Priority priority) {
            this.task.setPriority(priority);
         }

         public void raisePriority(Priority priority) {
            this.task.raisePriority(priority);
         }

         @Override
         public void run() {
            ((StarLightInterface.ServerLightQueue)super.queue).chunkTasks.remove(super.chunkCoordinate, this);
            this.runTasks();
         }
      }
   }
}
