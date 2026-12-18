package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class StarLightEngine {
   protected static final BlockState AIR_BLOCK_STATE = Blocks.AIR.defaultBlockState();
   protected static final StarLightEngine.AxisDirection[] DIRECTIONS = StarLightEngine.AxisDirection.values();
   protected static final StarLightEngine.AxisDirection[] AXIS_DIRECTIONS = DIRECTIONS;
   protected static final StarLightEngine.AxisDirection[] ONLY_HORIZONTAL_DIRECTIONS = new StarLightEngine.AxisDirection[]{
      StarLightEngine.AxisDirection.POSITIVE_X,
      StarLightEngine.AxisDirection.NEGATIVE_X,
      StarLightEngine.AxisDirection.POSITIVE_Z,
      StarLightEngine.AxisDirection.NEGATIVE_Z
   };
   protected LevelChunkSection[] sectionCache;
   protected SWMRNibbleArray[] nibbleCache;
   protected boolean[] notifyUpdateCache;
   protected final ChunkAccess[] chunkCache = new ChunkAccess[25];
   protected final boolean[][] emptinessMapCache = new boolean[25][];
   protected final BlockPos.MutableBlockPos lightEmissionPos = new BlockPos.MutableBlockPos();
   protected int encodeOffsetX;
   protected int encodeOffsetY;
   protected int encodeOffsetZ;
   protected int coordinateOffset;
   protected int chunkOffsetX;
   protected int chunkOffsetY;
   protected int chunkOffsetZ;
   protected int chunkIndexOffset;
   protected int chunkSectionIndexOffset;
   protected final boolean skylightPropagator;
   protected final int emittedLightMask;
   protected boolean isClientSide;
   protected Level world;
   protected int minLightSection;
   protected int maxLightSection;
   protected int minSection;
   protected int maxSection;
   protected final int[] chunkCheckDelayedUpdatesCenter = new int[256];
   protected final int[] chunkCheckDelayedUpdatesNeighbour = new int[256];
   protected static final long FLAG_WRITE_LEVEL = 2305843009213693952L;
   protected static final long FLAG_RECHECK_LEVEL = 4611686018427387904L;
   protected static final long FLAG_HAS_SIDED_TRANSPARENT_BLOCKS = Long.MIN_VALUE;
   protected long[] increaseQueue = new long[4096];
   protected int increaseQueueInitialLength;
   protected long[] decreaseQueue = new long[4096];
   protected int decreaseQueueInitialLength;
   protected static final StarLightEngine.AxisDirection[][] OLD_CHECK_DIRECTIONS = new StarLightEngine.AxisDirection[64][];
   protected static final int ALL_DIRECTIONS_BITSET = 63;

   protected StarLightEngine(boolean skylightPropagator) {
      this.skylightPropagator = skylightPropagator;
      this.emittedLightMask = skylightPropagator ? 0 : 15;
   }

   public void setWorld(Level world) {
      this.world = world;
      if (world != null) {
         this.isClientSide = world.isClientSide();
         this.minLightSection = WorldUtil.getMinLightSection(world);
         this.maxLightSection = WorldUtil.getMaxLightSection(world);
         this.minSection = WorldUtil.getMinSection(world);
         this.maxSection = WorldUtil.getMaxSection(world);
         int minArraySize = 25 * (this.maxLightSection - this.minLightSection + 1 + 2);
         if (this.sectionCache == null || this.sectionCache.length < minArraySize) {
            this.sectionCache = new LevelChunkSection[minArraySize];
         }

         if (this.nibbleCache == null || this.nibbleCache.length < minArraySize) {
            this.nibbleCache = new SWMRNibbleArray[minArraySize];
         }

         if (this.notifyUpdateCache == null || this.notifyUpdateCache.length < minArraySize) {
            this.notifyUpdateCache = new boolean[minArraySize];
         }
      }
   }

   protected final void setupEncodeOffset(int centerX, int centerY, int centerZ) {
      this.encodeOffsetX = 31 - centerX;
      this.encodeOffsetY = -(this.minLightSection - 1) << 4;
      this.encodeOffsetZ = 31 - centerZ;
      this.coordinateOffset = this.encodeOffsetX + (this.encodeOffsetZ << 6) + (this.encodeOffsetY << 12);
      this.chunkOffsetX = 2 - (centerX >> 4);
      this.chunkOffsetY = -(this.minLightSection - 1);
      this.chunkOffsetZ = 2 - (centerZ >> 4);
      this.chunkIndexOffset = this.chunkOffsetX + 5 * this.chunkOffsetZ;
      this.chunkSectionIndexOffset = this.chunkIndexOffset + 25 * this.chunkOffsetY;
   }

   protected final void setupCaches(LightChunkGetter chunkProvider, int centerX, int centerY, int centerZ, boolean relaxed, boolean tryToLoadChunksFor2Radius) {
      int centerChunkX = centerX >> 4;
      int centerChunkY = centerY >> 4;
      int centerChunkZ = centerZ >> 4;
      this.setupEncodeOffset(centerChunkX * 16 + 7, centerChunkY * 16 + 7, centerChunkZ * 16 + 7);
      int radius = tryToLoadChunksFor2Radius ? 2 : 1;

      for (int dz = -radius; dz <= radius; dz++) {
         for (int dx = -radius; dx <= radius; dx++) {
            int cx = centerChunkX + dx;
            int cz = centerChunkZ + dz;
            boolean isTwoRadius = Math.max(Math.abs(dx), Math.abs(dz)) == 2;
            ChunkAccess chunk = (ChunkAccess)chunkProvider.getChunkForLighting(cx, cz);
            if (chunk == null) {
               if (!(relaxed | isTwoRadius)) {
                  throw new IllegalArgumentException("Trying to propagate light update before 1 radius neighbours ready");
               }
            } else if (this.canUseChunk(chunk)) {
               this.setChunkInCache(cx, cz, chunk);
               this.setEmptinessMapCache(cx, cz, this.getEmptinessMap(chunk));
               if (!isTwoRadius) {
                  this.setBlocksForChunkInCache(cx, cz, chunk.getSections());
                  this.setNibblesForChunkInCache(cx, cz, this.getNibblesOnChunk(chunk));
               }
            }
         }
      }
   }

   protected final ChunkAccess getChunkInCache(int chunkX, int chunkZ) {
      return this.chunkCache[chunkX + 5 * chunkZ + this.chunkIndexOffset];
   }

   protected final void setChunkInCache(int chunkX, int chunkZ, ChunkAccess chunk) {
      this.chunkCache[chunkX + 5 * chunkZ + this.chunkIndexOffset] = chunk;
   }

   protected final LevelChunkSection getChunkSection(int chunkX, int chunkY, int chunkZ) {
      return this.sectionCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset];
   }

   protected final void setChunkSectionInCache(int chunkX, int chunkY, int chunkZ, LevelChunkSection section) {
      this.sectionCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset] = section;
   }

   protected final void setBlocksForChunkInCache(int chunkX, int chunkZ, LevelChunkSection[] sections) {
      for (int cy = this.minLightSection; cy <= this.maxLightSection; cy++) {
         this.setChunkSectionInCache(
            chunkX, cy, chunkZ, sections == null ? null : (cy >= this.minSection && cy <= this.maxSection ? sections[cy - this.minSection] : null)
         );
      }
   }

   protected final SWMRNibbleArray getNibbleFromCache(int chunkX, int chunkY, int chunkZ) {
      return this.nibbleCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset];
   }

   protected final SWMRNibbleArray[] getNibblesForChunkFromCache(int chunkX, int chunkZ) {
      SWMRNibbleArray[] ret = new SWMRNibbleArray[this.maxLightSection - this.minLightSection + 1];

      for (int cy = this.minLightSection; cy <= this.maxLightSection; cy++) {
         ret[cy - this.minLightSection] = this.nibbleCache[chunkX + 5 * chunkZ + cy * 25 + this.chunkSectionIndexOffset];
      }

      return ret;
   }

   protected final void setNibbleInCache(int chunkX, int chunkY, int chunkZ, SWMRNibbleArray nibble) {
      this.nibbleCache[chunkX + 5 * chunkZ + 25 * chunkY + this.chunkSectionIndexOffset] = nibble;
   }

   protected final void setNibblesForChunkInCache(int chunkX, int chunkZ, SWMRNibbleArray[] nibbles) {
      for (int cy = this.minLightSection; cy <= this.maxLightSection; cy++) {
         this.setNibbleInCache(chunkX, cy, chunkZ, nibbles == null ? null : nibbles[cy - this.minLightSection]);
      }
   }

   protected final void updateVisible(LightChunkGetter lightAccess) {
      int index = 0;

      for (int max = this.nibbleCache.length; index < max; index++) {
         SWMRNibbleArray nibble = this.nibbleCache[index];
         if (this.notifyUpdateCache[index] || nibble != null && nibble.isDirty()) {
            int chunkX = index % 5 - this.chunkOffsetX;
            int chunkZ = index / 5 % 5 - this.chunkOffsetZ;
            int ySections = this.maxSection - this.minSection + 1;
            int chunkY = index / 25 % (ySections + 2 + 2) - this.chunkOffsetY;
            if (nibble != null && nibble.updateVisible() || this.notifyUpdateCache[index]) {
               lightAccess.onLightUpdate(this.skylightPropagator ? LightLayer.SKY : LightLayer.BLOCK, SectionPos.of(chunkX, chunkY, chunkZ));
            }
         }
      }
   }

   protected final void destroyCaches() {
      Arrays.fill(this.sectionCache, null);
      Arrays.fill(this.nibbleCache, null);
      Arrays.fill(this.chunkCache, null);
      Arrays.fill(this.emptinessMapCache, null);
      if (this.isClientSide) {
         Arrays.fill(this.notifyUpdateCache, false);
      }
   }

   protected final BlockState getBlockState(int worldX, int worldY, int worldZ) {
      LevelChunkSection section = this.sectionCache[(worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset];
      if (section != null) {
         return section.hasOnlyAir() ? AIR_BLOCK_STATE : section.getBlockState(worldX & 15, worldY & 15, worldZ & 15);
      } else {
         return AIR_BLOCK_STATE;
      }
   }

   protected final BlockState getBlockState(int sectionIndex, int localIndex) {
      LevelChunkSection section = this.sectionCache[sectionIndex];
      if (section != null) {
         return section.hasOnlyAir() ? AIR_BLOCK_STATE : section.states.get(localIndex);
      } else {
         return AIR_BLOCK_STATE;
      }
   }

   protected final int getLightLevel(int worldX, int worldY, int worldZ) {
      SWMRNibbleArray nibble = this.nibbleCache[(worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset];
      return nibble == null ? 0 : nibble.getUpdating(worldX & 15 | (worldZ & 15) << 4 | (worldY & 15) << 8);
   }

   protected final int getLightLevel(int sectionIndex, int localIndex) {
      SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
      return nibble == null ? 0 : nibble.getUpdating(localIndex);
   }

   protected final void setLightLevel(int worldX, int worldY, int worldZ, int level) {
      int sectionIndex = (worldX >> 4) + 5 * (worldZ >> 4) + 25 * (worldY >> 4) + this.chunkSectionIndexOffset;
      SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
      if (nibble != null) {
         nibble.set(worldX & 15 | (worldZ & 15) << 4 | (worldY & 15) << 8, level);
         if (this.isClientSide) {
            int cx1 = worldX - 1 >> 4;
            int cx2 = worldX + 1 >> 4;
            int cy1 = worldY - 1 >> 4;
            int cy2 = worldY + 1 >> 4;
            int cz1 = worldZ - 1 >> 4;
            int cz2 = worldZ + 1 >> 4;

            for (int x = cx1; x <= cx2; x++) {
               for (int y = cy1; y <= cy2; y++) {
                  for (int z = cz1; z <= cz2; z++) {
                     this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
                  }
               }
            }
         }
      }
   }

   protected final void postLightUpdate(int worldX, int worldY, int worldZ) {
      if (this.isClientSide) {
         int cx1 = worldX - 1 >> 4;
         int cx2 = worldX + 1 >> 4;
         int cy1 = worldY - 1 >> 4;
         int cy2 = worldY + 1 >> 4;
         int cz1 = worldZ - 1 >> 4;
         int cz2 = worldZ + 1 >> 4;

         for (int x = cx1; x <= cx2; x++) {
            for (int y = cy1; y <= cy2; y++) {
               for (int z = cz1; z <= cz2; z++) {
                  this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
               }
            }
         }
      }
   }

   protected final void setLightLevel(int sectionIndex, int localIndex, int worldX, int worldY, int worldZ, int level) {
      SWMRNibbleArray nibble = this.nibbleCache[sectionIndex];
      if (nibble != null) {
         nibble.set(localIndex, level);
         if (this.isClientSide) {
            int cx1 = worldX - 1 >> 4;
            int cx2 = worldX + 1 >> 4;
            int cy1 = worldY - 1 >> 4;
            int cy2 = worldY + 1 >> 4;
            int cz1 = worldZ - 1 >> 4;
            int cz2 = worldZ + 1 >> 4;

            for (int x = cx1; x <= cx2; x++) {
               for (int y = cy1; y <= cy2; y++) {
                  for (int z = cz1; z <= cz2; z++) {
                     this.notifyUpdateCache[x + 5 * z + 25 * y + this.chunkSectionIndexOffset] = true;
                  }
               }
            }
         }
      }
   }

   protected final boolean[] getEmptinessMap(int chunkX, int chunkZ) {
      return this.emptinessMapCache[chunkX + 5 * chunkZ + this.chunkIndexOffset];
   }

   protected final void setEmptinessMapCache(int chunkX, int chunkZ, boolean[] emptinessMap) {
      this.emptinessMapCache[chunkX + 5 * chunkZ + this.chunkIndexOffset] = emptinessMap;
   }

   public static SWMRNibbleArray[] getFilledEmptyLight(LevelHeightAccessor world) {
      return getFilledEmptyLight(WorldUtil.getTotalLightSections(world));
   }

   private static SWMRNibbleArray[] getFilledEmptyLight(int totalLightSections) {
      SWMRNibbleArray[] ret = new SWMRNibbleArray[totalLightSections];
      int i = 0;

      for (int len = ret.length; i < len; i++) {
         ret[i] = new SWMRNibbleArray(null, true);
      }

      return ret;
   }

   protected abstract boolean[] getEmptinessMap(ChunkAccess var1);

   protected abstract void setEmptinessMap(ChunkAccess var1, boolean[] var2);

   protected abstract SWMRNibbleArray[] getNibblesOnChunk(ChunkAccess var1);

   protected abstract void setNibbles(ChunkAccess var1, SWMRNibbleArray[] var2);

   protected abstract boolean canUseChunk(ChunkAccess var1);

   public final void blocksChangedInChunk(LightChunkGetter lightAccess, int chunkX, int chunkZ, Set<BlockPos> positions, Boolean[] changedSections) {
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);

      try {
         ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
         if (chunk != null) {
            if (changedSections != null) {
               boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, changedSections, false);
               if (ret != null) {
                  this.setEmptinessMap(chunk, ret);
               }
            }

            if (!positions.isEmpty()) {
               this.propagateBlockChanges(lightAccess, chunk, positions);
            }

            this.updateVisible(lightAccess);
            return;
         }
      } finally {
         this.destroyCaches();
      }
   }

   protected abstract void propagateBlockChanges(LightChunkGetter var1, ChunkAccess var2, Set<BlockPos> var3);

   protected abstract void checkBlock(LightChunkGetter var1, int var2, int var3, int var4);

   protected abstract int calculateLightValue(LightChunkGetter var1, int var2, int var3, int var4, int var5);

   protected void checkChunkEdge(LightChunkGetter lightAccess, ChunkAccess chunk, int chunkX, int chunkY, int chunkZ) {
      SWMRNibbleArray currNibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
      if (currNibble != null) {
         for (StarLightEngine.AxisDirection direction : ONLY_HORIZONTAL_DIRECTIONS) {
            int neighbourOffX = direction.x;
            int neighbourOffZ = direction.z;
            SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(chunkX + neighbourOffX, chunkY, chunkZ + neighbourOffZ);
            if (neighbourNibble != null && (currNibble.isInitialisedUpdating() || neighbourNibble.isInitialisedUpdating())) {
               int incX;
               int incZ;
               int startX;
               int startZ;
               if (neighbourOffX != 0) {
                  incX = 0;
                  incZ = 1;
                  if (direction.x < 0) {
                     startX = chunkX << 4;
                  } else {
                     startX = chunkX << 4 | 15;
                  }

                  startZ = chunkZ << 4;
               } else {
                  incX = 1;
                  incZ = 0;
                  if (neighbourOffZ < 0) {
                     startZ = chunkZ << 4;
                  } else {
                     startZ = chunkZ << 4 | 15;
                  }

                  startX = chunkX << 4;
               }

               int centerDelayedChecks = 0;
               int neighbourDelayedChecks = 0;
               int currY = chunkY << 4;

               for (int maxY = currY | 15; currY <= maxY; currY++) {
                  int i = 0;
                  int currX = startX;

                  for (int currZ = startZ; i < 16; currZ += incZ) {
                     int neighbourX = currX + neighbourOffX;
                     int neighbourZ = currZ + neighbourOffZ;
                     int currentIndex = currX & 15 | (currZ & 15) << 4 | (currY & 15) << 8;
                     int currentLevel = currNibble.getUpdating(currentIndex);
                     int neighbourIndex = neighbourX & 15 | (neighbourZ & 15) << 4 | (currY & 15) << 8;
                     int neighbourLevel = neighbourNibble.getUpdating(neighbourIndex);
                     if (this.calculateLightValue(lightAccess, currX, currY, currZ, currentLevel) != currentLevel) {
                        this.chunkCheckDelayedUpdatesCenter[centerDelayedChecks++] = currentIndex;
                     }

                     if (this.calculateLightValue(lightAccess, neighbourX, currY, neighbourZ, neighbourLevel) != neighbourLevel) {
                        this.chunkCheckDelayedUpdatesNeighbour[neighbourDelayedChecks++] = neighbourIndex;
                     }

                     i++;
                     currX += incX;
                  }
               }

               currY = chunkX << 4;
               int currentChunkOffZ = chunkZ << 4;
               int neighbourChunkOffX = chunkX + direction.x << 4;
               int neighbourChunkOffZ = chunkZ + direction.z << 4;
               int chunkOffY = chunkY << 4;
               int i = 0;

               for (int len = Math.max(centerDelayedChecks, neighbourDelayedChecks); i < len; i++) {
                  if (i < centerDelayedChecks) {
                     int value = this.chunkCheckDelayedUpdatesCenter[i];
                     this.checkBlock(lightAccess, currY | value & 15, chunkOffY | value >>> 8, currentChunkOffZ | value >>> 4 & 15);
                  }

                  if (i < neighbourDelayedChecks) {
                     int value = this.chunkCheckDelayedUpdatesNeighbour[i];
                     this.checkBlock(lightAccess, neighbourChunkOffX | value & 15, chunkOffY | value >>> 8, neighbourChunkOffZ | value >>> 4 & 15);
                  }
               }
            }
         }
      }
   }

   protected void checkChunkEdges(LightChunkGetter lightAccess, ChunkAccess chunk, ShortCollection sections) {
      ChunkPos chunkPos = chunk.getPos();
      int chunkX = chunkPos.x;
      int chunkZ = chunkPos.z;
      ShortIterator iterator = sections.iterator();

      while (iterator.hasNext()) {
         this.checkChunkEdge(lightAccess, chunk, chunkX, iterator.nextShort(), chunkZ);
      }

      this.performLightDecrease(lightAccess);
   }

   protected void checkChunkEdges(LightChunkGetter lightAccess, ChunkAccess chunk, int fromSection, int toSection) {
      ChunkPos chunkPos = chunk.getPos();
      int chunkX = chunkPos.x;
      int chunkZ = chunkPos.z;

      for (int currSectionY = toSection; currSectionY >= fromSection; currSectionY--) {
         this.checkChunkEdge(lightAccess, chunk, chunkX, currSectionY, chunkZ);
      }

      this.performLightDecrease(lightAccess);
   }

   protected final void propagateNeighbourLevels(LightChunkGetter lightAccess, ChunkAccess chunk, int fromSection, int toSection) {
      ChunkPos chunkPos = chunk.getPos();
      int chunkX = chunkPos.x;
      int chunkZ = chunkPos.z;

      for (int currSectionY = toSection; currSectionY >= fromSection; currSectionY--) {
         SWMRNibbleArray currNibble = this.getNibbleFromCache(chunkX, currSectionY, chunkZ);
         if (currNibble != null) {
            for (StarLightEngine.AxisDirection direction : ONLY_HORIZONTAL_DIRECTIONS) {
               int neighbourOffX = direction.x;
               int neighbourOffZ = direction.z;
               SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(chunkX + neighbourOffX, currSectionY, chunkZ + neighbourOffZ);
               if (neighbourNibble != null && neighbourNibble.isInitialisedUpdating()) {
                  int incX;
                  int incZ;
                  int startX;
                  int startZ;
                  if (neighbourOffX != 0) {
                     incX = 0;
                     incZ = 1;
                     if (direction.x < 0) {
                        startX = (chunkX << 4) - 1;
                     } else {
                        startX = (chunkX << 4) + 16;
                     }

                     startZ = chunkZ << 4;
                  } else {
                     incX = 1;
                     incZ = 0;
                     if (neighbourOffZ < 0) {
                        startZ = (chunkZ << 4) - 1;
                     } else {
                        startZ = (chunkZ << 4) + 16;
                     }

                     startX = chunkX << 4;
                  }

                  long propagateDirection = 1L << direction.getOpposite().ordinal();
                  int encodeOffset = this.coordinateOffset;
                  int currY = currSectionY << 4;

                  for (int maxY = currY | 15; currY <= maxY; currY++) {
                     int i = 0;
                     int currX = startX;

                     for (int currZ = startZ; i < 16; currZ += incZ) {
                        int level = neighbourNibble.getUpdating(currX & 15 | (currZ & 15) << 4 | (currY & 15) << 8);
                        if (level > 1) {
                           this.appendToIncreaseQueue(
                              currX + (currZ << 6) + (currY << 12) + encodeOffset & 268435455L
                                 | (level & 15L) << 28
                                 | propagateDirection << 32
                                 | Long.MIN_VALUE
                           );
                        }

                        i++;
                        currX += incX;
                     }
                  }
               }
            }
         }
      }
   }

   public static Boolean[] getEmptySectionsForChunk(ChunkAccess chunk) {
      LevelChunkSection[] sections = chunk.getSections();
      Boolean[] ret = new Boolean[sections.length];

      for (int i = 0; i < sections.length; i++) {
         if (sections[i] != null && !sections[i].hasOnlyAir()) {
            ret[i] = Boolean.FALSE;
         } else {
            ret[i] = Boolean.TRUE;
         }
      }

      return ret;
   }

   public final void forceHandleEmptySectionChanges(LightChunkGetter lightAccess, ChunkAccess chunk, Boolean[] emptinessChanges) {
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);

      try {
         this.setChunkInCache(chunkX, chunkZ, chunk);
         this.setBlocksForChunkInCache(chunkX, chunkZ, chunk.getSections());
         this.setNibblesForChunkInCache(chunkX, chunkZ, this.getNibblesOnChunk(chunk));
         this.setEmptinessMapCache(chunkX, chunkZ, this.getEmptinessMap(chunk));
         boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptinessChanges, false);
         if (ret != null) {
            this.setEmptinessMap(chunk, ret);
         }

         this.updateVisible(lightAccess);
      } finally {
         this.destroyCaches();
      }
   }

   public final void handleEmptySectionChanges(LightChunkGetter lightAccess, int chunkX, int chunkZ, Boolean[] emptinessChanges) {
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);

      try {
         ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
         if (chunk != null) {
            boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptinessChanges, false);
            if (ret != null) {
               this.setEmptinessMap(chunk, ret);
            }

            this.updateVisible(lightAccess);
            return;
         }
      } finally {
         this.destroyCaches();
      }
   }

   protected abstract void initNibble(int var1, int var2, int var3, boolean var4, boolean var5);

   protected abstract void setNibbleNull(int var1, int var2, int var3);

   protected final boolean[] handleEmptySectionChanges(LightChunkGetter lightAccess, ChunkAccess chunk, Boolean[] emptinessChanges, boolean unlit) {
      Level world = (Level)lightAccess.getLevel();
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;
      boolean[] chunkEmptinessMap = this.getEmptinessMap(chunkX, chunkZ);
      boolean[] ret = null;
      boolean needsInit = unlit || chunkEmptinessMap == null;
      if (needsInit) {
         this.setEmptinessMapCache(chunkX, chunkZ, ret = chunkEmptinessMap = new boolean[WorldUtil.getTotalSections(world)]);
      }

      for (int sectionIndex = emptinessChanges.length - 1; sectionIndex >= 0; sectionIndex--) {
         Boolean valueBoxed = emptinessChanges[sectionIndex];
         if (valueBoxed == null) {
            if (!needsInit) {
               continue;
            }

            LevelChunkSection section = this.getChunkSection(chunkX, sectionIndex + this.minSection, chunkZ);
            emptinessChanges[sectionIndex] = valueBoxed = section != null && !section.hasOnlyAir() ? Boolean.FALSE : Boolean.TRUE;
         }

         chunkEmptinessMap[sectionIndex] = valueBoxed;
      }

      for (int sectionIndex = emptinessChanges.length - 1; sectionIndex >= 0; sectionIndex--) {
         Boolean valueBoxed = emptinessChanges[sectionIndex];
         int sectionY = sectionIndex + this.minSection;
         if (valueBoxed != null) {
            boolean empty = valueBoxed;
            if (!empty) {
               for (int dz = -1; dz <= 1; dz++) {
                  for (int dx = -1; dx <= 1; dx++) {
                     boolean extrude = (dx | dz) != 0 || !unlit;

                     for (int dy = 1; dy >= -1; dy--) {
                        this.initNibble(dx + chunkX, dy + sectionY, dz + chunkZ, extrude, false);
                     }
                  }
               }
            }
         }
      }

      for (int dz = -1; dz <= 1; dz++) {
         for (int dx = -1; dx <= 1; dx++) {
            boolean neighboursLoaded = true;

            label104:
            for (int dz2 = -1; dz2 <= 1; dz2++) {
               for (int dx2 = -1; dx2 <= 1; dx2++) {
                  if (this.getEmptinessMap(dx + dx2 + chunkX, dz + dz2 + chunkZ) == null) {
                     neighboursLoaded = false;
                     break label104;
                  }
               }
            }

            for (int sectionY = this.maxLightSection; sectionY >= this.minLightSection; sectionY--) {
               boolean allEmpty = true;

               label132:
               for (int dy2 = -1; dy2 <= 1; dy2++) {
                  for (int dz2 = -1; dz2 <= 1; dz2++) {
                     for (int dx2 = -1; dx2 <= 1; dx2++) {
                        int y = sectionY + dy2;
                        if (y >= this.minSection && y <= this.maxSection) {
                           boolean[] emptinessMap = this.getEmptinessMap(dx + dx2 + chunkX, dz + dz2 + chunkZ);
                           if (emptinessMap != null) {
                              if (!emptinessMap[y - this.minSection]) {
                                 allEmpty = false;
                                 break label132;
                              }
                           } else {
                              LevelChunkSection section = this.getChunkSection(dx + dx2 + chunkX, y, dz + dz2 + chunkZ);
                              if (section != null && !section.hasOnlyAir()) {
                                 allEmpty = false;
                                 break label132;
                              }
                           }
                        }
                     }
                  }
               }

               if (allEmpty & neighboursLoaded) {
                  this.setNibbleNull(dx + chunkX, sectionY, dz + chunkZ);
               } else if (!allEmpty) {
                  boolean extrude = (dx | dz) != 0 || !unlit;
                  this.initNibble(dx + chunkX, sectionY, dz + chunkZ, extrude, false);
               }
            }
         }
      }

      return ret;
   }

   public final void checkChunkEdges(LightChunkGetter lightAccess, int chunkX, int chunkZ) {
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, false);

      try {
         ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
         if (chunk != null) {
            this.checkChunkEdges(lightAccess, chunk, this.minLightSection, this.maxLightSection);
            this.updateVisible(lightAccess);
            return;
         }
      } finally {
         this.destroyCaches();
      }
   }

   public final void checkChunkEdges(LightChunkGetter lightAccess, int chunkX, int chunkZ, ShortCollection sections) {
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, false);

      try {
         ChunkAccess chunk = this.getChunkInCache(chunkX, chunkZ);
         if (chunk != null) {
            this.checkChunkEdges(lightAccess, chunk, sections);
            this.updateVisible(lightAccess);
            return;
         }
      } finally {
         this.destroyCaches();
      }
   }

   protected abstract void lightChunk(LightChunkGetter var1, ChunkAccess var2, boolean var3);

   public final void light(LightChunkGetter lightAccess, ChunkAccess chunk, Boolean[] emptySections) {
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;
      this.setupCaches(lightAccess, chunkX * 16 + 7, 128, chunkZ * 16 + 7, true, true);

      try {
         SWMRNibbleArray[] nibbles = getFilledEmptyLight(this.maxLightSection - this.minLightSection + 1);
         this.setChunkInCache(chunkX, chunkZ, chunk);
         this.setBlocksForChunkInCache(chunkX, chunkZ, chunk.getSections());
         this.setNibblesForChunkInCache(chunkX, chunkZ, nibbles);
         this.setEmptinessMapCache(chunkX, chunkZ, this.getEmptinessMap(chunk));
         boolean[] ret = this.handleEmptySectionChanges(lightAccess, chunk, emptySections, true);
         if (ret != null) {
            this.setEmptinessMap(chunk, ret);
         }

         this.lightChunk(lightAccess, chunk, true);
         this.setNibbles(chunk, nibbles);
         this.updateVisible(lightAccess);
      } finally {
         this.destroyCaches();
      }
   }

   public final void relightChunks(LightChunkGetter lightAccess, Set<ChunkPos> chunks, Consumer<ChunkPos> chunkLightCallback, IntConsumer onComplete) {
      Long2ObjectOpenHashMap<SWMRNibbleArray[]> nibblesByChunk = new Long2ObjectOpenHashMap<>();
      Long2ObjectOpenHashMap<boolean[]> emptinessMapByChunk = new Long2ObjectOpenHashMap<>();
      int[] neighbourLightOrder = new int[]{0, 0, -1, 0, 0, -1, 1, 0, 0, 1, -1, 1, 1, 1, -1, -1, 1, -1};
      int lightCalls = 0;

      for (ChunkPos chunkPos : chunks) {
         int chunkX = chunkPos.x;
         int chunkZ = chunkPos.z;
         ChunkAccess chunk = (ChunkAccess)lightAccess.getChunkForLighting(chunkX, chunkZ);
         if (chunk == null || !this.canUseChunk(chunk)) {
            throw new IllegalStateException();
         }

         int i = 0;

         for (int len = neighbourLightOrder.length; i < len; i += 2) {
            int dx = neighbourLightOrder[i];
            int dz = neighbourLightOrder[i + 1];
            int neighbourX = dx + chunkX;
            int neighbourZ = dz + chunkZ;
            ChunkAccess neighbour = (ChunkAccess)lightAccess.getChunkForLighting(neighbourX, neighbourZ);
            if (neighbour != null && this.canUseChunk(neighbour) && nibblesByChunk.get(CoordinateUtils.getChunkKey(neighbourX, neighbourZ)) == null) {
               this.setupEncodeOffset(neighbourX * 16 + 7, 128, neighbourZ * 16 + 7);

               try {
                  for (int dz2 = -1; dz2 <= 1; dz2++) {
                     for (int dx2 = -1; dx2 <= 1; dx2++) {
                        int neighbourX2 = neighbourX + dx2;
                        int neighbourZ2 = neighbourZ + dz2;
                        long key = CoordinateUtils.getChunkKey(neighbourX2, neighbourZ2);
                        ChunkAccess neighbour2 = (ChunkAccess)lightAccess.getChunkForLighting(neighbourX2, neighbourZ2);
                        if (neighbour2 != null && this.canUseChunk(neighbour2)) {
                           SWMRNibbleArray[] nibbles = nibblesByChunk.get(key);
                           if (nibbles != null) {
                              this.setChunkInCache(neighbourX2, neighbourZ2, neighbour2);
                              this.setBlocksForChunkInCache(neighbourX2, neighbourZ2, neighbour2.getSections());
                              this.setNibblesForChunkInCache(neighbourX2, neighbourZ2, nibbles);
                              this.setEmptinessMapCache(neighbourX2, neighbourZ2, emptinessMapByChunk.get(key));
                           }
                        }
                     }
                  }

                  long key = CoordinateUtils.getChunkKey(neighbourX, neighbourZ);
                  SWMRNibbleArray[] nibbles = getFilledEmptyLight(this.world);
                  nibblesByChunk.put(key, nibbles);
                  this.setChunkInCache(neighbourX, neighbourZ, neighbour);
                  this.setBlocksForChunkInCache(neighbourX, neighbourZ, neighbour.getSections());
                  this.setNibblesForChunkInCache(neighbourX, neighbourZ, nibbles);
                  boolean[] neighbourEmptiness = this.handleEmptySectionChanges(lightAccess, neighbour, getEmptySectionsForChunk(neighbour), true);
                  emptinessMapByChunk.put(key, neighbourEmptiness);
                  if (chunks.contains(new ChunkPos(neighbourX, neighbourZ))) {
                     this.setEmptinessMap(neighbour, neighbourEmptiness);
                  }

                  this.lightChunk(lightAccess, neighbour, false);
               } finally {
                  this.destroyCaches();
               }
            }
         }

         SWMRNibbleArray[] nibbles = nibblesByChunk.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));

         for (SWMRNibbleArray nibble : nibbles) {
            nibble.updateVisible();
         }

         this.setNibbles(chunk, nibbles);

         for (int y = this.minLightSection; y <= this.maxLightSection; y++) {
            lightAccess.onLightUpdate(this.skylightPropagator ? LightLayer.SKY : LightLayer.BLOCK, SectionPos.of(chunkX, y, chunkZ));
         }

         if (chunkLightCallback != null) {
            chunkLightCallback.accept(chunkPos);
         }

         lightCalls++;
      }

      if (onComplete != null) {
         onComplete.accept(lightCalls);
      }
   }

   protected final long[] resizeIncreaseQueue() {
      return this.increaseQueue = Arrays.copyOf(this.increaseQueue, Math.max(4, this.increaseQueue.length + (this.increaseQueue.length >>> 1)));
   }

   protected final long[] resizeDecreaseQueue() {
      return this.decreaseQueue = Arrays.copyOf(this.decreaseQueue, Math.max(4, this.decreaseQueue.length + (this.decreaseQueue.length >>> 1)));
   }

   protected final void appendToIncreaseQueue(long value) {
      int idx = this.increaseQueueInitialLength++;
      long[] queue = this.increaseQueue;
      if (idx >= queue.length) {
         queue = this.resizeIncreaseQueue();
         queue[idx] = value;
      } else {
         queue[idx] = value;
      }
   }

   protected final void appendToDecreaseQueue(long value) {
      int idx = this.decreaseQueueInitialLength++;
      long[] queue = this.decreaseQueue;
      if (idx >= queue.length) {
         queue = this.resizeDecreaseQueue();
         queue[idx] = value;
      } else {
         queue[idx] = value;
      }
   }

   protected final void performLightIncrease(LightChunkGetter lightAccess) {
      BlockGetter world = lightAccess.getLevel();
      long[] queue = this.increaseQueue;
      int queueReadIndex = 0;
      int queueLength = this.increaseQueueInitialLength;
      this.increaseQueueInitialLength = 0;
      int decodeOffsetX = -this.encodeOffsetX;
      int decodeOffsetY = -this.encodeOffsetY;
      int decodeOffsetZ = -this.encodeOffsetZ;
      int encodeOffset = this.coordinateOffset;
      int sectionOffset = this.chunkSectionIndexOffset;

      while (true) {
         long queueValue;
         int posX;
         int posZ;
         int posY;
         int propagatedLightLevel;
         StarLightEngine.AxisDirection[] checkDirections;
         while (true) {
            if (queueReadIndex >= queueLength) {
               return;
            }

            queueValue = queue[queueReadIndex++];
            posX = ((int)queueValue & 63) + decodeOffsetX;
            posZ = ((int)queueValue >>> 6 & 63) + decodeOffsetZ;
            posY = ((int)queueValue >>> 12 & 65535) + decodeOffsetY;
            propagatedLightLevel = (int)(queueValue >>> 28 & 15L);
            checkDirections = OLD_CHECK_DIRECTIONS[(int)(queueValue >>> 32 & 63L)];
            if ((queueValue & 4611686018427387904L) != 0L) {
               if (this.getLightLevel(posX, posY, posZ) != propagatedLightLevel) {
                  continue;
               }
               break;
            }

            if ((queueValue & 2305843009213693952L) != 0L) {
               this.setLightLevel(posX, posY, posZ, propagatedLightLevel);
            }
            break;
         }

         if ((queueValue & Long.MIN_VALUE) == 0L) {
            for (StarLightEngine.AxisDirection propagate : checkDirections) {
               int offX = posX + propagate.x;
               int offY = posY + propagate.y;
               int offZ = posZ + propagate.z;
               int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
               int localIndex = offX & 15 | (offZ & 15) << 4 | (offY & 15) << 8;
               SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
               int currentLevel;
               if (currentNibble != null && (currentLevel = currentNibble.getUpdating(localIndex)) < propagatedLightLevel - 1) {
                  BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                  if (blockState != null) {
                     long flags = 0L;
                     if (blockState.starlight$isConditionallyFullOpaque()) {
                        VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                        if (Shapes.faceShapeOccludes(Shapes.empty(), cullingFace)) {
                           continue;
                        }

                        flags |= Long.MIN_VALUE;
                     }

                     int opacity = blockState.getLightBlock();
                     int targetLevel = propagatedLightLevel - Math.max(1, opacity);
                     if (targetLevel > currentLevel) {
                        currentNibble.set(localIndex, targetLevel);
                        this.postLightUpdate(offX, offY, offZ);
                        if (targetLevel > 1) {
                           if (queueLength >= queue.length) {
                              queue = this.resizeIncreaseQueue();
                           }

                           queue[queueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                              | (targetLevel & 15L) << 28
                              | propagate.everythingButTheOppositeDirection << 32
                              | flags;
                        }
                     }
                  }
               }
            }
         } else {
            BlockState fromBlock = this.getBlockState(posX, posY, posZ);

            for (StarLightEngine.AxisDirection propagate : checkDirections) {
               int offX = posX + propagate.x;
               int offY = posY + propagate.y;
               int offZ = posZ + propagate.z;
               VoxelShape fromShape = fromBlock.starlight$isConditionallyFullOpaque() ? fromBlock.getFaceOcclusionShape(propagate.nms) : Shapes.empty();
               if (fromShape == Shapes.empty() || !Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
                  int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
                  int localIndex = offX & 15 | (offZ & 15) << 4 | (offY & 15) << 8;
                  SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
                  int currentLevel;
                  if (currentNibble != null && (currentLevel = currentNibble.getUpdating(localIndex)) < propagatedLightLevel - 1) {
                     BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                     if (blockState != null) {
                        long flags = 0L;
                        if (blockState.starlight$isConditionallyFullOpaque()) {
                           VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                           if (Shapes.faceShapeOccludes(fromShape, cullingFace)) {
                              continue;
                           }

                           flags |= Long.MIN_VALUE;
                        }

                        int opacity = blockState.getLightBlock();
                        int targetLevel = propagatedLightLevel - Math.max(1, opacity);
                        if (targetLevel > currentLevel) {
                           currentNibble.set(localIndex, targetLevel);
                           this.postLightUpdate(offX, offY, offZ);
                           if (targetLevel > 1) {
                              if (queueLength >= queue.length) {
                                 queue = this.resizeIncreaseQueue();
                              }

                              queue[queueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                                 | (targetLevel & 15L) << 28
                                 | propagate.everythingButTheOppositeDirection << 32
                                 | flags;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   protected final void performLightDecrease(LightChunkGetter lightAccess) {
      BlockGetter world = lightAccess.getLevel();
      long[] queue = this.decreaseQueue;
      long[] increaseQueue = this.increaseQueue;
      int queueReadIndex = 0;
      int queueLength = this.decreaseQueueInitialLength;
      this.decreaseQueueInitialLength = 0;
      int increaseQueueLength = this.increaseQueueInitialLength;
      int decodeOffsetX = -this.encodeOffsetX;
      int decodeOffsetY = -this.encodeOffsetY;
      int decodeOffsetZ = -this.encodeOffsetZ;
      int encodeOffset = this.coordinateOffset;
      int sectionOffset = this.chunkSectionIndexOffset;
      int emittedMask = this.emittedLightMask;
      PlatformHooks platformHooks = PlatformHooks.get();

      while (queueReadIndex < queueLength) {
         long queueValue = queue[queueReadIndex++];
         int posX = ((int)queueValue & 63) + decodeOffsetX;
         int posZ = ((int)queueValue >>> 6 & 63) + decodeOffsetZ;
         int posY = ((int)queueValue >>> 12 & 65535) + decodeOffsetY;
         int propagatedLightLevel = (int)(queueValue >>> 28 & 15L);
         StarLightEngine.AxisDirection[] checkDirections = OLD_CHECK_DIRECTIONS[(int)(queueValue >>> 32 & 63L)];
         if ((queueValue & Long.MIN_VALUE) == 0L) {
            for (StarLightEngine.AxisDirection propagate : checkDirections) {
               int offX = posX + propagate.x;
               int offY = posY + propagate.y;
               int offZ = posZ + propagate.z;
               int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
               int localIndex = offX & 15 | (offZ & 15) << 4 | (offY & 15) << 8;
               SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
               int lightLevel;
               if (currentNibble != null && (lightLevel = currentNibble.getUpdating(localIndex)) != 0) {
                  BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                  if (blockState != null) {
                     this.lightEmissionPos.set(offX, offY, offZ);
                     long flags = 0L;
                     if (blockState.starlight$isConditionallyFullOpaque()) {
                        VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                        if (Shapes.faceShapeOccludes(Shapes.empty(), cullingFace)) {
                           continue;
                        }

                        flags |= Long.MIN_VALUE;
                     }

                     int opacity = blockState.getLightBlock();
                     int targetLevel = Math.max(0, propagatedLightLevel - Math.max(1, opacity));
                     if (lightLevel > targetLevel) {
                        if (increaseQueueLength >= increaseQueue.length) {
                           increaseQueue = this.resizeIncreaseQueue();
                        }

                        increaseQueue[increaseQueueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                           | (lightLevel & 15L) << 28
                           | 270582939648L
                           | 4611686018427387904L
                           | flags;
                     } else {
                        int emittedLight = platformHooks.getLightEmission(blockState, world, this.lightEmissionPos) & emittedMask;
                        if (emittedLight != 0) {
                           if (increaseQueueLength >= increaseQueue.length) {
                              increaseQueue = this.resizeIncreaseQueue();
                           }

                           increaseQueue[increaseQueueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                              | (emittedLight & 15L) << 28
                              | 270582939648L
                              | flags
                              | 2305843009213693952L;
                        }

                        currentNibble.set(localIndex, 0);
                        this.postLightUpdate(offX, offY, offZ);
                        if (targetLevel > 0) {
                           if (queueLength >= queue.length) {
                              queue = this.resizeDecreaseQueue();
                           }

                           queue[queueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                              | (targetLevel & 15L) << 28
                              | propagate.everythingButTheOppositeDirection << 32
                              | flags;
                        }
                     }
                  }
               }
            }
         } else {
            BlockState fromBlock = this.getBlockState(posX, posY, posZ);

            for (StarLightEngine.AxisDirection propagate : checkDirections) {
               int offX = posX + propagate.x;
               int offY = posY + propagate.y;
               int offZ = posZ + propagate.z;
               int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
               int localIndex = offX & 15 | (offZ & 15) << 4 | (offY & 15) << 8;
               VoxelShape fromShape = fromBlock.starlight$isConditionallyFullOpaque() ? fromBlock.getFaceOcclusionShape(propagate.nms) : Shapes.empty();
               if (fromShape == Shapes.empty() || !Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
                  SWMRNibbleArray currentNibble = this.nibbleCache[sectionIndex];
                  int lightLevel;
                  if (currentNibble != null && (lightLevel = currentNibble.getUpdating(localIndex)) != 0) {
                     BlockState blockState = this.getBlockState(sectionIndex, localIndex);
                     if (blockState != null) {
                        this.lightEmissionPos.set(offX, offY, offZ);
                        long flags = 0L;
                        if (blockState.starlight$isConditionallyFullOpaque()) {
                           VoxelShape cullingFace = blockState.getFaceOcclusionShape(propagate.getOpposite().nms);
                           if (Shapes.faceShapeOccludes(fromShape, cullingFace)) {
                              continue;
                           }

                           flags |= Long.MIN_VALUE;
                        }

                        int opacity = blockState.getLightBlock();
                        int targetLevel = Math.max(0, propagatedLightLevel - Math.max(1, opacity));
                        if (lightLevel > targetLevel) {
                           if (increaseQueueLength >= increaseQueue.length) {
                              increaseQueue = this.resizeIncreaseQueue();
                           }

                           increaseQueue[increaseQueueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                              | (lightLevel & 15L) << 28
                              | 270582939648L
                              | 4611686018427387904L
                              | flags;
                        } else {
                           int emittedLight = platformHooks.getLightEmission(blockState, world, this.lightEmissionPos) & emittedMask;
                           if (emittedLight != 0) {
                              if (increaseQueueLength >= increaseQueue.length) {
                                 increaseQueue = this.resizeIncreaseQueue();
                              }

                              increaseQueue[increaseQueueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                                 | (emittedLight & 15L) << 28
                                 | 270582939648L
                                 | flags
                                 | 2305843009213693952L;
                           }

                           currentNibble.set(localIndex, 0);
                           this.postLightUpdate(offX, offY, offZ);
                           if (targetLevel > 0) {
                              if (queueLength >= queue.length) {
                                 queue = this.resizeDecreaseQueue();
                              }

                              queue[queueLength++] = offX + (offZ << 6) + (offY << 12) + encodeOffset & 268435455L
                                 | (targetLevel & 15L) << 28
                                 | propagate.everythingButTheOppositeDirection << 32
                                 | flags;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      this.increaseQueueInitialLength = increaseQueueLength;
      this.performLightIncrease(lightAccess);
   }

   static {
      for (int i = 0; i < OLD_CHECK_DIRECTIONS.length; i++) {
         List<StarLightEngine.AxisDirection> directions = new ArrayList<>();
         int bitset = i;
         int len = Integer.bitCount(i);

         for (int index = 0; index < len; bitset ^= IntegerUtil.getTrailingBit(bitset)) {
            directions.add(AXIS_DIRECTIONS[IntegerUtil.trailingZeros(bitset)]);
            index++;
         }

         OLD_CHECK_DIRECTIONS[i] = directions.toArray(new StarLightEngine.AxisDirection[0]);
      }
   }

   protected enum AxisDirection {
      POSITIVE_X(1, 0, 0, Direction.EAST),
      NEGATIVE_X(-1, 0, 0, Direction.WEST),
      POSITIVE_Z(0, 0, 1, Direction.SOUTH),
      NEGATIVE_Z(0, 0, -1, Direction.NORTH),
      POSITIVE_Y(0, 1, 0, Direction.UP),
      NEGATIVE_Y(0, -1, 0, Direction.DOWN);

      protected StarLightEngine.AxisDirection opposite;
      public final int x;
      public final int y;
      public final int z;
      public final Direction nms;
      public final long everythingButThisDirection;
      public final long everythingButTheOppositeDirection;

      AxisDirection(final int x, final int y, final int z, final Direction nms) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.nms = nms;
         this.everythingButThisDirection = 63 ^ 1 << this.ordinal();
         this.everythingButTheOppositeDirection = 63 ^ 1 << (this.ordinal() ^ 1);
      }

      public StarLightEngine.AxisDirection getOpposite() {
         return this.opposite;
      }

      static {
         POSITIVE_X.opposite = NEGATIVE_X;
         NEGATIVE_X.opposite = POSITIVE_X;
         POSITIVE_Z.opposite = NEGATIVE_Z;
         NEGATIVE_Z.opposite = POSITIVE_Z;
         POSITIVE_Y.opposite = NEGATIVE_Y;
         NEGATIVE_Y.opposite = POSITIVE_Y;
      }
   }
}
