// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public class CombinedHeightmapUpdate
{
    public static void updateHeightmaps(Heightmap heightmap0, Heightmap heightmap1, Heightmap heightmap2, Heightmap heightmap3, final LevelChunk worldChunk, final int x, final int y, final int z, final BlockState state) {
        final int height0 = heightmap0.getFirstAvailable(x, z);
        final int height2 = heightmap1.getFirstAvailable(x, z);
        final int height3 = heightmap2.getFirstAvailable(x, z);
        final int height4 = heightmap3.getFirstAvailable(x, z);
        int heightmapsToUpdate = 4;
        if (y + 2 <= height0) {
            heightmap0 = null;
            --heightmapsToUpdate;
        }
        if (y + 2 <= height2) {
            heightmap1 = null;
            --heightmapsToUpdate;
        }
        if (y + 2 <= height3) {
            heightmap2 = null;
            --heightmapsToUpdate;
        }
        if (y + 2 <= height4) {
            heightmap3 = null;
            --heightmapsToUpdate;
        }
        if (heightmapsToUpdate == 0) {
            return;
        }
        final Predicate<BlockState> blockPredicate0 = (heightmap0 == null) ? null : heightmap0.isOpaque;
        final Predicate<BlockState> blockPredicate2 = (heightmap1 == null) ? null : heightmap1.isOpaque;
        final Predicate<BlockState> blockPredicate3 = (heightmap2 == null) ? null : heightmap2.isOpaque;
        final Predicate<BlockState> blockPredicate4 = (heightmap3 == null) ? null : heightmap3.isOpaque;
        if (heightmap0 != null) {
            if (blockPredicate0.test(state)) {
                if (y >= height0) {
                    heightmap0.setHeight(x, z, y + 1);
                }
                heightmap0 = null;
                --heightmapsToUpdate;
            }
            else if (height0 != y + 1) {
                heightmap0 = null;
                --heightmapsToUpdate;
            }
        }
        if (heightmap1 != null) {
            if (blockPredicate2.test(state)) {
                if (y >= height2) {
                    heightmap1.setHeight(x, z, y + 1);
                }
                heightmap1 = null;
                --heightmapsToUpdate;
            }
            else if (height2 != y + 1) {
                heightmap1 = null;
                --heightmapsToUpdate;
            }
        }
        if (heightmap2 != null) {
            if (blockPredicate3.test(state)) {
                if (y >= height3) {
                    heightmap2.setHeight(x, z, y + 1);
                }
                heightmap2 = null;
                --heightmapsToUpdate;
            }
            else if (height3 != y + 1) {
                heightmap2 = null;
                --heightmapsToUpdate;
            }
        }
        if (heightmap3 != null) {
            if (blockPredicate4.test(state)) {
                if (y >= height4) {
                    heightmap3.setHeight(x, z, y + 1);
                }
                heightmap3 = null;
                --heightmapsToUpdate;
            }
            else if (height4 != y + 1) {
                heightmap3 = null;
                --heightmapsToUpdate;
            }
        }
        if (heightmapsToUpdate == 0) {
            return;
        }
        final int bottomY = worldChunk.getMinY();
        for (int searchY = y - 1; searchY >= bottomY && heightmapsToUpdate > 0; --searchY) {
            final BlockState blockState = worldChunk.getBlockState(x, searchY, z);
            if (heightmap0 != null && blockPredicate0.test(blockState)) {
                heightmap0.setHeight(x, z, searchY + 1);
                heightmap0 = null;
                --heightmapsToUpdate;
            }
            if (heightmap1 != null && blockPredicate2.test(blockState)) {
                heightmap1.setHeight(x, z, searchY + 1);
                heightmap1 = null;
                --heightmapsToUpdate;
            }
            if (heightmap2 != null && blockPredicate3.test(blockState)) {
                heightmap2.setHeight(x, z, searchY + 1);
                heightmap2 = null;
                --heightmapsToUpdate;
            }
            if (heightmap3 != null && blockPredicate4.test(blockState)) {
                heightmap3.setHeight(x, z, searchY + 1);
                heightmap3 = null;
                --heightmapsToUpdate;
            }
        }
        if (heightmap0 != null) {
            heightmap0.setHeight(x, z, bottomY);
        }
        if (heightmap1 != null) {
            heightmap1.setHeight(x, z, bottomY);
        }
        if (heightmap2 != null) {
            heightmap2.setHeight(x, z, bottomY);
        }
        if (heightmap3 != null) {
            heightmap3.setHeight(x, z, bottomY);
        }
    }
}
