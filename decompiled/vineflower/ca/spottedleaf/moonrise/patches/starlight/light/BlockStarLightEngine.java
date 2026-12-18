package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockStarLightEngine extends StarLightEngine {
   protected final BlockPos.MutableBlockPos recalcCenterPos = new BlockPos.MutableBlockPos();

   public BlockStarLightEngine() {
      super(false);
   }

   @Override
   protected boolean[] getEmptinessMap(ChunkAccess chunk) {
      return chunk.starlight$getBlockEmptinessMap();
   }

   @Override
   protected void setEmptinessMap(ChunkAccess chunk, boolean[] to) {
      chunk.starlight$setBlockEmptinessMap(to);
   }

   @Override
   protected SWMRNibbleArray[] getNibblesOnChunk(ChunkAccess chunk) {
      return chunk.starlight$getBlockNibbles();
   }

   @Override
   protected void setNibbles(ChunkAccess chunk, SWMRNibbleArray[] to) {
      chunk.starlight$setBlockNibbles(to);
   }

   @Override
   protected boolean canUseChunk(ChunkAccess chunk) {
      return chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && (super.isClientSide || chunk.isLightCorrect());
   }

   @Override
   protected void setNibbleNull(int chunkX, int chunkY, int chunkZ) {
      SWMRNibbleArray nibble = this.getNibbleFromCache(chunkX, chunkY, chunkZ);
      if (nibble != null) {
         nibble.setHidden();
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

            this.setNibbleInCache(chunkX, chunkY, chunkZ, new SWMRNibbleArray());
         } else {
            nibble.setNonNull();
         }
      }
   }

   @Override
   protected final void checkBlock(LightChunkGetter lightAccess, int worldX, int worldY, int worldZ) {
      int encodeOffset = super.coordinateOffset;
      int emittedMask = super.emittedLightMask;
      int currentLevel = this.getLightLevel(worldX, worldY, worldZ);
      BlockState blockState = this.getBlockState(worldX, worldY, worldZ);
      int emittedLevel = PlatformHooks.get().getLightEmission(blockState, lightAccess.getLevel(), super.lightEmissionPos.set(worldX, worldY, worldZ))
         & emittedMask;
      this.setLightLevel(worldX, worldY, worldZ, emittedLevel);
      if (emittedLevel != 0) {
         this.appendToIncreaseQueue(
            worldX + (worldZ << 6) + (worldY << 12) + encodeOffset & 268435455L
               | (emittedLevel & 15L) << 28
               | 270582939648L
               | (blockState.starlight$isConditionallyFullOpaque() ? Long.MIN_VALUE : 0L)
         );
      }

      this.appendToDecreaseQueue(worldX + (worldZ << 6) + (worldY << 12) + encodeOffset & 268435455L | (currentLevel & 15L) << 28 | 270582939648L);
   }

   @Override
   protected int calculateLightValue(LightChunkGetter lightAccess, int worldX, int worldY, int worldZ, int expect) {
      this.recalcCenterPos.set(worldX, worldY, worldZ);
      BlockState centerState = this.getBlockState(worldX, worldY, worldZ);
      BlockGetter world = lightAccess.getLevel();
      int level = PlatformHooks.get().getLightEmission(centerState, world, this.recalcCenterPos) & super.emittedLightMask;
      if (level < 14 && level <= expect) {
         int opacity = Math.max(1, centerState.getLightBlock());
         if (opacity >= 15) {
            return level;
         }

         BlockState conditionallyOpaqueState;
         if (centerState.starlight$isConditionallyFullOpaque()) {
            conditionallyOpaqueState = centerState;
         } else {
            conditionallyOpaqueState = null;
         }

         int sectionOffset = super.chunkSectionIndexOffset;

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
      } else {
         return level;
      }
   }

   @Override
   protected void propagateBlockChanges(LightChunkGetter lightAccess, ChunkAccess atChunk, Set<BlockPos> positions) {
      for (BlockPos pos : positions) {
         this.checkBlock(lightAccess, pos.getX(), pos.getY(), pos.getZ());
      }

      this.performLightDecrease(lightAccess);
   }

   protected List<BlockPos> getSources(LightChunkGetter lightAccess, ChunkAccess chunk) {
      List<BlockPos> sources = new ArrayList<>();
      int offX = chunk.getPos().x << 4;
      int offZ = chunk.getPos().z << 4;
      PlatformHooks platformHooks = PlatformHooks.get();
      BlockGetter world = lightAccess.getLevel();
      LevelChunkSection[] sections = chunk.getSections();

      for (int sectionY = super.minSection; sectionY <= super.maxSection; sectionY++) {
         LevelChunkSection section = sections[sectionY - super.minSection];
         if (!section.hasOnlyAir() && section.maybeHas(platformHooks.maybeHasLightEmission())) {
            PalettedContainer<BlockState> states = section.states;
            int offY = sectionY << 4;
            BlockPos.MutableBlockPos mutablePos = super.lightEmissionPos;

            for (int index = 0; index < 4096; index++) {
               BlockState state = states.get(index);
               mutablePos.set(offX | index & 15, offY | index >>> 8, offZ | index >>> 4 & 15);
               if (platformHooks.getLightEmission(state, world, mutablePos) != 0) {
                  sources.add(mutablePos.immutable());
               }
            }
         }
      }

      return sources;
   }

   @Override
   public void lightChunk(LightChunkGetter lightAccess, ChunkAccess chunk, boolean needsEdgeChecks) {
      BlockGetter world = lightAccess.getLevel();
      PlatformHooks platformHooks = PlatformHooks.get();
      int emittedMask = super.emittedLightMask;
      List<BlockPos> positions = this.getSources(lightAccess, chunk);
      int i = 0;

      for (int len = positions.size(); i < len; i++) {
         BlockPos pos = positions.get(i);
         BlockState blockState = this.getBlockState(pos.getX(), pos.getY(), pos.getZ());
         int emittedLight = platformHooks.getLightEmission(blockState, world, pos) & emittedMask;
         if (emittedLight > this.getLightLevel(pos.getX(), pos.getY(), pos.getZ())) {
            this.appendToIncreaseQueue(
               pos.getX() + (pos.getZ() << 6) + (pos.getY() << 12) + super.coordinateOffset & 268435455L
                  | (emittedLight & 15L) << 28
                  | 270582939648L
                  | (blockState.starlight$isConditionallyFullOpaque() ? Long.MIN_VALUE : 0L)
            );
            this.setLightLevel(pos.getX(), pos.getY(), pos.getZ(), emittedLight);
         }
      }

      if (needsEdgeChecks) {
         this.performLightIncrease(lightAccess);
         this.checkChunkEdges(lightAccess, chunk, super.minLightSection, super.maxLightSection);
      } else {
         this.propagateNeighbourLevels(lightAccess, chunk, super.minLightSection, super.maxLightSection);
         this.performLightIncrease(lightAccess);
      }
   }
}
