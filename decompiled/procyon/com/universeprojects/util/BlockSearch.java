// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockBox;
import net.minecraft.world.level.LevelReader;

public class BlockSearch
{
    public static boolean hasAtLeast(final LevelReader levelReader, final BlockBox box, final Block requiredBlock, int requiredCount) {
        final Predicate<BlockState> predicate = blockState -> blockState.is(requiredBlock);
        final int minX = box.min().getX();
        final int minY = box.min().getY();
        final int minZ = box.min().getZ();
        final int maxX = box.max().getX();
        final int maxY = box.max().getY();
        final int maxZ = box.max().getZ();
        final int minChunkX = SectionPos.blockToSectionCoord(minX);
        final int maxChunkX = SectionPos.blockToSectionCoord(maxX);
        final int minChunkZ = SectionPos.blockToSectionCoord(minZ);
        final int maxChunkZ = SectionPos.blockToSectionCoord(maxZ);
        final int minSectionY = SectionPos.blockToSectionCoord(minY);
        final int maxSectionY = SectionPos.blockToSectionCoord(maxY);
        final int baseSectionY = levelReader.getMinSectionY();
        for (int chunkX = minChunkX; chunkX <= maxChunkX; ++chunkX) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; ++chunkZ) {
                final ChunkAccess chunk = levelReader.getChunk(chunkX, chunkZ);
                for (int sectionY = minSectionY; sectionY <= maxSectionY; ++sectionY) {
                    final int sectionIndex = sectionY - baseSectionY;
                    if (sectionIndex < 0 || sectionIndex >= chunk.getSectionsCount()) {
                        if (requiredBlock == Blocks.VOID_AIR) {
                            return true;
                        }
                    }
                    else {
                        final LevelChunkSection section = chunk.getSection(sectionIndex);
                        if (section.maybeHas(predicate)) {
                            final int sectionMinX = Math.max(minX, chunkX << 4);
                            final int sectionMinY = Math.max(minY, sectionY << 4);
                            final int sectionMinZ = Math.max(minZ, chunkZ << 4);
                            final int sectionMaxX = Math.min(maxX, (chunkX << 4) + 15);
                            final int sectionMaxY = Math.min(maxY, (sectionY << 4) + 15);
                            final int sectionMaxZ = Math.min(maxZ, (chunkZ << 4) + 15);
                            requiredCount -= countBlocksInBoxInSection(section, sectionMinX, sectionMinY, sectionMinZ, sectionMaxX, sectionMaxY, sectionMaxZ, requiredBlock, requiredCount);
                            if (requiredCount <= 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    
    public static int countBlocksInBoxInSection(final LevelChunkSection section, final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ, final Block requiredBlock, final int findMax) {
        int found = 0;
        for (int y = minY; y <= maxY; ++y) {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    if (section.getBlockState(x & 0xF, y & 0xF, z & 0xF).is(requiredBlock) && ++found >= findMax) {
                        return found;
                    }
                }
            }
        }
        return found;
    }
}
