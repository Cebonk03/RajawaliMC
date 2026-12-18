package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.moonrise.common.util.WorldUtil;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import it.unimi.dsi.fastutil.shorts.ShortIterator;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SkyStarLightEngine extends StarLightEngine {
   protected final int[] heightMapBlockChange = new int[256];
   protected boolean[] nullPropagationCheckCache;

   public SkyStarLightEngine() {
      super(true);
      Arrays.fill(this.heightMapBlockChange, Integer.MIN_VALUE);
   }

   @Override
   public void setWorld(Level world) {
      super.setWorld(world);
      if (world != null) {
         int minArraySize = WorldUtil.getTotalLightSections(world);
         if (this.nullPropagationCheckCache == null || this.nullPropagationCheckCache.length < minArraySize) {
            this.nullPropagationCheckCache = new boolean[minArraySize];
         }
      }
   }

   @Override
   protected void initNibble(int chunkX, int chunkY, int chunkZ, boolean extrude, boolean initRemovedNibbles) {
      if (chunkY >= super.minLightSection && chunkY <= super.maxLightSection && this.getChunkInCache(chunkX, chunkZ) != null) {
         SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
         if (nibble == null) {
            if (!initRemovedNibbles) {
               throw new IllegalStateException();
            }

            this.setNibbleInCache(chunkX, chunkY, chunkZ, nibble = new SWMRNibbleArray(null, true));
         }

         this.initNibble(nibble, chunkX, chunkY, chunkZ, extrude);
      }
   }

   @Override
   protected void setNibbleNull(int chunkX, int chunkY, int chunkZ) {
      SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
      if (nibble != null) {
         nibble.setNull();
      }
   }

   protected final void initNibble(SWMRNibbleArray currNibble, int chunkX, int chunkY, int chunkZ, boolean extrude) {
      if (currNibble.isNullNibbleUpdating()) {
         boolean[] emptinessMap = this.getEmptinessMap(chunkX, chunkZ);
         int lowestY = super.minLightSection - 1;
         int currY = super.maxSection;

         while (currY >= super.minSection) {
            label51: {
               if (emptinessMap == null) {
                  LevelChunkSection current = this.getChunkSection(chunkX, currY, chunkZ);
                  if (current != null && !current.hasOnlyAir()) {
                     break label51;
                  }
               } else if (!emptinessMap[currY - super.minSection]) {
                  break label51;
               }

               currY--;
               continue;
            }

            lowestY = currY;
            break;
         }

         if (chunkY > lowestY) {
            SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
            nibble.setNonNull();
            nibble.setFull();
         } else {
            if (extrude) {
               for (int currYx = chunkY + 1; currYx <= super.maxLightSection; currYx++) {
                  SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, currYx, chunkZ);
                  if (nibble != null && !nibble.isNullNibbleUpdating()) {
                     currNibble.setNonNull();
                     currNibble.extrudeLower(nibble);
                     break;
                  }
               }
            } else {
               currNibble.setNonNull();
            }
         }
      }
   }

   protected final void rewriteNibbleCacheForSkylight(ChunkAccess chunk) {
      int index = 0;

      for (int max = super.nibbleCache.length; index < max; index++) {
         SWMRNibbleArray nibble = super.nibbleCache[index];
         if (nibble != null && nibble.isNullNibbleUpdating()) {
            super.nibbleCache[index] = null;
            nibble.updateVisible();
         }
      }
   }

   protected final boolean checkNullSection(int chunkX, int chunkY, int chunkZ, boolean extrudeInitialised) {
      if (chunkY >= super.minLightSection && chunkY <= super.maxLightSection && !this.nullPropagationCheckCache[chunkY - super.minLightSection]) {
         this.nullPropagationCheckCache[chunkY - super.minLightSection] = true;
         boolean needInitNeighbours = false;

         label53:
         for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
               SWMRNibbleArray nibble = this.getNibbleFromCache(dx + chunkX, chunkY, dz + chunkZ);
               if (nibble != null && !nibble.isNullNibbleUpdating()) {
                  needInitNeighbours = true;
                  break label53;
               }
            }
         }

         if (needInitNeighbours) {
            for (int dz = -1; dz <= 1; dz++) {
               for (int dx = -1; dx <= 1; dx++) {
                  this.initNibble(dx + chunkX, chunkY, dz + chunkZ, (dx | dz) == 0 ? extrudeInitialised : true, true);
               }
            }
         }

         return needInitNeighbours;
      } else {
         return false;
      }
   }

   protected final int getLightLevelExtruded(int worldX, int worldY, int worldZ) {
      int chunkX = worldX >> 4;
      int chunkY = worldY >> 4;
      int chunkZ = worldZ >> 4;
      SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
      if (nibble != null) {
         return nibble.getUpdating(worldX, worldY, worldZ);
      }

      while (++chunkY <= super.maxLightSection) {
         nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
         if (nibble != null) {
            return nibble.getUpdating(worldX, 0, worldZ);
         }
      }

      return 15;
   }

   @Override
   protected boolean[] getEmptinessMap(ChunkAccess chunk) {
      return chunk.starlight$getSkyEmptinessMap();
   }

   @Override
   protected void setEmptinessMap(ChunkAccess chunk, boolean[] to) {
      chunk.starlight$setSkyEmptinessMap(to);
   }

   @Override
   protected SWMRNibbleArray[] getNibblesOnChunk(ChunkAccess chunk) {
      return chunk.starlight$getSkyNibbles();
   }

   @Override
   protected void setNibbles(ChunkAccess chunk, SWMRNibbleArray[] to) {
      chunk.starlight$setSkyNibbles(to);
   }

   @Override
   protected boolean canUseChunk(ChunkAccess chunk) {
      return chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && (super.isClientSide || chunk.isLightCorrect());
   }

   @Override
   protected void checkChunkEdges(LightChunkGetter lightAccess, ChunkAccess chunk, int fromSection, int toSection) {
      Arrays.fill(this.nullPropagationCheckCache, false);
      this.rewriteNibbleCacheForSkylight(chunk);
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;

      for (int y = toSection; y >= fromSection; y--) {
         this.checkNullSection(chunkX, y, chunkZ, true);
      }

      super.checkChunkEdges(lightAccess, chunk, fromSection, toSection);
   }

   @Override
   protected void checkChunkEdges(LightChunkGetter lightAccess, ChunkAccess chunk, ShortCollection sections) {
      Arrays.fill(this.nullPropagationCheckCache, false);
      this.rewriteNibbleCacheForSkylight(chunk);
      int chunkX = chunk.getPos().x;
      int chunkZ = chunk.getPos().z;
      ShortIterator iterator = sections.iterator();

      while (iterator.hasNext()) {
         int y = iterator.nextShort();
         this.checkNullSection(chunkX, y, chunkZ, true);
      }

      super.checkChunkEdges(lightAccess, chunk, sections);
   }

   @Override
   protected void checkBlock(LightChunkGetter lightAccess, int worldX, int worldY, int worldZ) {
      int encodeOffset = super.coordinateOffset;
      int currentLevel = this.getLightLevel(worldX, worldY, worldZ);
      if (currentLevel == 15) {
         this.appendToIncreaseQueue(
            worldX + (worldZ << 6) + (worldY << 12) + encodeOffset & 268435455L | (currentLevel & 15L) << 28 | 270582939648L | Long.MIN_VALUE
         );
      } else {
         this.setLightLevel(worldX, worldY, worldZ, 0);
      }

      this.appendToDecreaseQueue(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset & 268435455L | (currentLevel & 15L) << 28 | 270582939648L);
   }

   @Override
   protected int calculateLightValue(LightChunkGetter lightAccess, int worldX, int worldY, int worldZ, int expect) {
      if (expect == 15) {
         return expect;
      }

      int sectionOffset = super.chunkSectionIndexOffset;
      BlockState centerState = this.getBlockState(worldX, worldY, worldZ);
      int opacity = Math.max(1, centerState.getLightBlock());
      BlockState conditionallyOpaqueState;
      if (centerState.starlight$isConditionallyFullOpaque()) {
         conditionallyOpaqueState = centerState;
      } else {
         conditionallyOpaqueState = null;
      }

      int level = 0;

      for (StarLightEngine.AxisDirection direction : StarLightEngine.AXIS_DIRECTIONS) {
         int offX = worldX + direction.x;
         int offY = worldY + direction.y;
         int offZ = worldZ + direction.z;
         int sectionIndex = (offX >> 4) + 5 * (offZ >> 4) + 25 * (offY >> 4) + sectionOffset;
         int neighbourLevel = this.getLightLevel(sectionIndex, offX & 15 | (offZ & 15) << 4 | (offY & 15) << 8);
         if (neighbourLevel - 1 > level) {
            BlockState neighbourState = this.getBlockState(offX, offY, offZ);
            if (neighbourState.starlight$isConditionallyFullOpaque()) {
               VoxelShape neighbourFace = neighbourState.getFaceOcclusionShape(direction.opposite.nms);
               VoxelShape thisFace = conditionallyOpaqueState == null ? Shapes.empty() : conditionallyOpaqueState.getFaceOcclusionShape(direction.nms);
               if (Shapes.faceShapeOccludes(thisFace, neighbourFace)) {
                  continue;
               }
            }

            int calculated = neighbourLevel - opacity;
            level = Math.max(calculated, level);
            if (level > expect) {
               return level;
            }
         }
      }

      return level;
   }

   @Override
   protected void propagateBlockChanges(LightChunkGetter lightAccess, ChunkAccess atChunk, Set<BlockPos> positions) {
      this.rewriteNibbleCacheForSkylight(atChunk);
      Arrays.fill(this.nullPropagationCheckCache, false);
      BlockGetter world = lightAccess.getLevel();
      int chunkX = atChunk.getPos().x;
      int chunkZ = atChunk.getPos().z;
      int heightMapOffset = chunkX * -16 + chunkZ * -256;

      for (BlockPos pos : positions) {
         int index = pos.getX() + (pos.getZ() << 4) + heightMapOffset;
         int curr = this.heightMapBlockChange[index];
         if (pos.getY() > curr) {
            this.heightMapBlockChange[index] = pos.getY();
         }
      }

      for (int index = 0; index < 256; index++) {
         int maxY = this.heightMapBlockChange[index];
         if (maxY != Integer.MIN_VALUE) {
            this.heightMapBlockChange[index] = Integer.MIN_VALUE;
            int columnX = index & 15 | chunkX << 4;
            int columnZ = index >>> 4 | chunkZ << 4;
            int maxPropagationY = this.tryPropagateSkylight(world, columnX, maxY, columnZ, true, true);
            long propagateDirection = StarLightEngine.AxisDirection.POSITIVE_Y.everythingButThisDirection;
            int encodeOffset = super.coordinateOffset;
            if (this.getLightLevelExtruded(columnX, maxPropagationY, columnZ) == 15) {
               this.checkNullSection(columnX >> 4, maxPropagationY >> 4, columnZ >> 4, true);

               for (int currY = maxPropagationY; currY >= super.minLightSection << 4; currY--) {
                  if ((currY & 15) == 15) {
                     this.checkNullSection(columnX >> 4, currY >> 4, columnZ >> 4, true);
                  }

                  SWMRNibbleArray nibble = this.getNibbleFromCache(columnX >> 4, currY >> 4, columnZ >> 4);
                  if (nibble == null) {
                     currY &= -16;
                  } else {
                     if (nibble.getUpdating(columnX, currY, columnZ) != 15) {
                        break;
                     }

                     this.appendToDecreaseQueue(columnX + (columnZ << 6) + (currY << 12) + encodeOffset & 268435455L | 4026531840L | propagateDirection << 32);
                  }
               }
            }
         }
      }

      this.processDelayedIncreases();
      this.processDelayedDecreases();

      for (BlockPos pos : positions) {
         this.checkBlock(lightAccess, pos.getX(), pos.getY(), pos.getZ());
      }

      this.performLightDecrease(lightAccess);
   }

   @Override
   protected void lightChunk(LightChunkGetter lightAccess, ChunkAccess chunk, boolean needsEdgeChecks) {
      this.rewriteNibbleCacheForSkylight(chunk);
      Arrays.fill(this.nullPropagationCheckCache, false);
      BlockGetter world = lightAccess.getLevel();
      ChunkPos chunkPos = chunk.getPos();
      int chunkX = chunkPos.x;
      int chunkZ = chunkPos.z;
      LevelChunkSection[] sections = chunk.getSections();
      int highestNonEmptySection = super.maxSection;

      while (
         highestNonEmptySection == super.minSection - 1
            || sections[highestNonEmptySection - super.minSection] == null
            || sections[highestNonEmptySection - super.minSection].hasOnlyAir()
      ) {
         this.checkNullSection(chunkX, highestNonEmptySection, chunkZ, false);

         for (StarLightEngine.AxisDirection direction : StarLightEngine.ONLY_HORIZONTAL_DIRECTIONS) {
            int neighbourX = chunkX + direction.x;
            int neighbourZ = chunkZ + direction.z;
            SWMRNibbleArray neighbourNibble = this.getNibbleFromCache(neighbourX, highestNonEmptySection, neighbourZ);
            if (neighbourNibble != null) {
               int incX;
               int incZ;
               int startX;
               int startZ;
               if (direction.x != 0) {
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
                  if (direction.z < 0) {
                     startZ = chunkZ << 4;
                  } else {
                     startZ = chunkZ << 4 | 15;
                  }

                  startX = chunkX << 4;
               }

               int encodeOffset = super.coordinateOffset;
               long propagateDirection = 1L << direction.ordinal();
               int currY = highestNonEmptySection << 4;

               for (int maxY = currY | 15; currY <= maxY; currY++) {
                  int i = 0;
                  int currX = startX;

                  for (int currZ = startZ; i < 16; currZ += incZ) {
                     this.appendToIncreaseQueue(currX + (currZ << 6) + (currY << 12) + encodeOffset & 268435455L | 4026531840L | propagateDirection << 32);
                     i++;
                     currX += incX;
                  }
               }
            }
         }

         if (highestNonEmptySection-- == super.minSection - 1) {
            break;
         }
      }

      if (highestNonEmptySection >= super.minSection) {
         int minX = chunkPos.x << 4;
         int maxX = chunkPos.x << 4 | 15;
         int minZ = chunkPos.z << 4;
         int maxZ = chunkPos.z << 4 | 15;
         int startY = highestNonEmptySection << 4 | 15;

         for (int currZ = minZ; currZ <= maxZ; currZ++) {
            for (int currX = minX; currX <= maxX; currX++) {
               this.tryPropagateSkylight(world, currX, startY + 1, currZ, false, false);
            }
         }
      }

      if (needsEdgeChecks) {
         this.performLightIncrease(lightAccess);

         for (int y = highestNonEmptySection; y >= super.minLightSection; y--) {
            this.checkNullSection(chunkX, y, chunkZ, false);
         }

         super.checkChunkEdges(lightAccess, chunk, super.minLightSection, highestNonEmptySection);
      } else {
         for (int y = highestNonEmptySection; y >= super.minLightSection; y--) {
            this.checkNullSection(chunkX, y, chunkZ, false);
         }

         this.propagateNeighbourLevels(lightAccess, chunk, super.minLightSection, highestNonEmptySection);
         this.performLightIncrease(lightAccess);
      }
   }

   protected final void processDelayedIncreases() {
      long[] queue = super.increaseQueue;
      int decodeOffsetX = -super.encodeOffsetX;
      int decodeOffsetY = -super.encodeOffsetY;
      int decodeOffsetZ = -super.encodeOffsetZ;
      int i = 0;

      for (int len = super.increaseQueueInitialLength; i < len; i++) {
         long queueValue = queue[i];
         int posX = ((int)queueValue & 63) + decodeOffsetX;
         int posZ = ((int)queueValue >>> 6 & 63) + decodeOffsetZ;
         int posY = ((int)queueValue >>> 12 & 65535) + decodeOffsetY;
         int propagatedLightLevel = (int)(queueValue >>> 28 & 15L);
         this.setLightLevel(posX, posY, posZ, propagatedLightLevel);
      }
   }

   protected final void processDelayedDecreases() {
      long[] queue = super.decreaseQueue;
      int decodeOffsetX = -super.encodeOffsetX;
      int decodeOffsetY = -super.encodeOffsetY;
      int decodeOffsetZ = -super.encodeOffsetZ;
      int i = 0;

      for (int len = super.decreaseQueueInitialLength; i < len; i++) {
         long queueValue = queue[i];
         int posX = ((int)queueValue & 63) + decodeOffsetX;
         int posZ = ((int)queueValue >>> 6 & 63) + decodeOffsetZ;
         int posY = ((int)queueValue >>> 12 & 65535) + decodeOffsetY;
         this.setLightLevel(posX, posY, posZ, 0);
      }
   }

   protected final int tryPropagateSkylight(BlockGetter world, int worldX, int startY, int worldZ, boolean extrudeInitialised, boolean delayLightSet) {
      int encodeOffset = super.coordinateOffset;
      long propagateDirection = StarLightEngine.AxisDirection.POSITIVE_Y.everythingButThisDirection;
      if (this.getLightLevelExtruded(worldX, startY + 1, worldZ) != 15) {
         return startY;
      }

      this.checkNullSection(worldX >> 4, startY >> 4, worldZ >> 4, extrudeInitialised);
      BlockState above = this.getBlockState(worldX, startY + 1, worldZ);

      while (startY >= super.minLightSection << 4) {
         if ((startY & 15) == 15) {
            this.checkNullSection(worldX >> 4, startY >> 4, worldZ >> 4, extrudeInitialised);
         }

         BlockState current = this.getBlockState(worldX, startY, worldZ);
         VoxelShape fromShape;
         if (above.starlight$isConditionallyFullOpaque()) {
            fromShape = above.getFaceOcclusionShape(StarLightEngine.AxisDirection.NEGATIVE_Y.nms);
            if (Shapes.faceShapeOccludes(Shapes.empty(), fromShape)) {
               break;
            }
         } else {
            fromShape = Shapes.empty();
         }

         long flags = 0L;
         if (current.starlight$isConditionallyFullOpaque()) {
            VoxelShape cullingFace = current.getFaceOcclusionShape(StarLightEngine.AxisDirection.POSITIVE_Y.nms);
            if (Shapes.faceShapeOccludes(fromShape, cullingFace)) {
               break;
            }

            flags |= Long.MIN_VALUE;
         }

         int opacity = current.getLightBlock();
         if (opacity > 0) {
            break;
         }

         this.appendToIncreaseQueue(worldX + (worldZ << 6) + (startY << 12) + encodeOffset & 268435455L | 4026531840L | propagateDirection << 32 | flags);
         above = current;
         if (this.getNibbleFromCache(worldX >> 4, startY >> 4, worldZ >> 4) == null) {
            super.increaseQueueInitialLength--;
            startY &= -16;
            above = StarLightEngine.AIR_BLOCK_STATE;
         } else if (!delayLightSet) {
            this.setLightLevel(worldX, startY, worldZ, 15);
         }

         startY--;
      }

      return startY;
   }
}
