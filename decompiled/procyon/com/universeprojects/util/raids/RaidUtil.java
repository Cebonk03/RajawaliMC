// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.raids;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class RaidUtil
{
    private RaidUtil() {
    }
    
    @Nullable
    public static BlockPos findRandomSpawnPos(final ServerLevel level, final BlockPos center, final int proximity, final int tries) {
        final int k = (proximity == 0) ? 2 : (2 - proximity);
        final BlockPos.MutableBlockPos blockposition_mutableblockposition = new BlockPos.MutableBlockPos();
        final SpawnPlacementType spawnplacementtype = SpawnPlacements.getPlacementType(EntityType.RAVAGER);
        for (int l = 0; l < tries; ++l) {
            final float f = level.random.nextFloat() * 6.2831855f;
            final int i1 = center.getX() + Mth.floor(Mth.cos(f) * 32.0f * k) + level.random.nextInt(5);
            final int j1 = center.getZ() + Mth.floor(Mth.sin(f) * 32.0f * k) + level.random.nextInt(5);
            final int k2 = level.getHeight(Heightmap.Types.WORLD_SURFACE, i1, j1);
            blockposition_mutableblockposition.set(i1, k2, j1);
            if ((!level.isVillage(blockposition_mutableblockposition) || proximity >= 2) && level.hasChunksAt(blockposition_mutableblockposition.getX() - 10, blockposition_mutableblockposition.getZ() - 10, blockposition_mutableblockposition.getX() + 10, blockposition_mutableblockposition.getZ() + 10) && level.isPositionEntityTicking(blockposition_mutableblockposition) && (spawnplacementtype.isSpawnPositionOk(level, blockposition_mutableblockposition, EntityType.RAVAGER) || (level.getBlockState(blockposition_mutableblockposition.below()).is(Blocks.SNOW) && level.getBlockState(blockposition_mutableblockposition).isAir()))) {
                return blockposition_mutableblockposition;
            }
        }
        return null;
    }
    
    public static Optional<BlockPos> getValidSpawnPos(final ServerLevel serverLevel, final BlockPos centerPosition, final int searchRadius) {
        for (int attempt = 0; attempt < 3; ++attempt) {
            final BlockPos randomSpawnPosition = findRandomSpawnPos(serverLevel, centerPosition, searchRadius, 1);
            if (randomSpawnPosition != null) {
                return Optional.of(randomSpawnPosition);
            }
        }
        return Optional.empty();
    }
}
