package com.universeprojects.util;

import java.util.function.Predicate;
import net.minecraft.core.BlockBox;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class BlockSearch {
   public static boolean hasAtLeast(LevelReader levelReader, BlockBox box, Block requiredBlock, int requiredCount) {
      Predicate<BlockState> predicate = blockState -> blockState.is(requiredBlock);
      int minX = box.min().getX();
      int minY = box.min().getY();
      int minZ = box.min().getZ();
      int maxX = box.max().getX();
      int maxY = box.max().getY();
      int maxZ = box.max().getZ();
      int minChunkX = SectionPos.blockToSectionCoord(minX);
      int maxChunkX = SectionPos.blockToSectionCoord(maxX);
      int minChunkZ = SectionPos.blockToSectionCoord(minZ);
      int maxChunkZ = SectionPos.blockToSectionCoord(maxZ);
      int minSectionY = SectionPos.blockToSectionCoord(minY);
      int maxSectionY = SectionPos.blockToSectionCoord(maxY);
      int baseSectionY = levelReader.getMinSectionY();

      for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
         for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
            ChunkAccess chunk = levelReader.getChunk(chunkX, chunkZ);

            for (int sectionY = minSectionY; sectionY <= maxSectionY; sectionY++) {
               int sectionIndex = sectionY - baseSectionY;
               if (sectionIndex >= 0 && sectionIndex < chunk.getSectionsCount()) {
                  LevelChunkSection section = chunk.getSection(sectionIndex);
                  if (section.maybeHas(predicate)) {
                     int sectionMinX = Math.max(minX, chunkX << 4);
                     int sectionMinY = Math.max(minY, sectionY << 4);
                     int sectionMinZ = Math.max(minZ, chunkZ << 4);
                     int sectionMaxX = Math.min(maxX, (chunkX << 4) + 15);
                     int sectionMaxY = Math.min(maxY, (sectionY << 4) + 15);
                     int sectionMaxZ = Math.min(maxZ, (chunkZ << 4) + 15);
                     requiredCount -= countBlocksInBoxInSection(
                        section, sectionMinX, sectionMinY, sectionMinZ, sectionMaxX, sectionMaxY, sectionMaxZ, requiredBlock, requiredCount
                     );
                     if (requiredCount <= 0) {
                        return true;
                     }
                  }
               } else if (requiredBlock == Blocks.VOID_AIR) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static int countBlocksInBoxInSection(
      LevelChunkSection section, int minX, int minY, int minZ, int maxX, int maxY, int maxZ, Block requiredBlock, int findMax
   ) {
      int found = 0;

      for (int y = minY; y <= maxY; y++) {
         for (int z = minZ; z <= maxZ; z++) {
            for (int x = minX; x <= maxX; x++) {
               if (section.getBlockState(x & 15, y & 15, z & 15).is(requiredBlock)) {
                  if (++found >= findMax) {
                     return found;
                  }
               }
            }
         }
      }

      return found;
   }
}
