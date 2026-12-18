/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.raids;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public final class RaidUtil {
    private static transient /* synthetic */ String HpCcUdjWCK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RaidUtil() {
    }

    @Nullable
    public static BlockPos findRandomSpawnPos(ServerLevel level, BlockPos center, int proximity, int tries) {
        int k = proximity == 0 ? 2 : 2 - proximity;
        BlockPos.MutableBlockPos blockposition_mutableblockposition = new BlockPos.MutableBlockPos();
        SpawnPlacementType spawnplacementtype = SpawnPlacements.getPlacementType(EntityType.RAVAGER);
        for (int l = 0; l < tries; ++l) {
            float f = level.random.nextFloat() * ((float)Math.PI * 2);
            int i1 = center.getX() + Mth.floor(Mth.cos(f) * 32.0f * (float)k) + level.random.nextInt(5);
            int j1 = center.getZ() + Mth.floor(Mth.sin(f) * 32.0f * (float)k) + level.random.nextInt(5);
            int k1 = level.getHeight(Heightmap.Types.WORLD_SURFACE, i1, j1);
            blockposition_mutableblockposition.set(i1, k1, j1);
            if (level.isVillage(blockposition_mutableblockposition) && proximity < 2 || !level.hasChunksAt(blockposition_mutableblockposition.getX() - 10, blockposition_mutableblockposition.getZ() - 10, blockposition_mutableblockposition.getX() + 10, blockposition_mutableblockposition.getZ() + 10) || !level.isPositionEntityTicking(blockposition_mutableblockposition) || !spawnplacementtype.isSpawnPositionOk(level, blockposition_mutableblockposition, EntityType.RAVAGER) && (!level.getBlockState((BlockPos)blockposition_mutableblockposition.below()).is(Blocks.SNOW) || !level.getBlockState(blockposition_mutableblockposition).isAir())) continue;
            return blockposition_mutableblockposition;
        }
        return null;
    }

    public static Optional<BlockPos> getValidSpawnPos(ServerLevel serverLevel, BlockPos centerPosition, int searchRadius) {
        for (int attempt = 0; attempt < 3; ++attempt) {
            BlockPos randomSpawnPosition = RaidUtil.findRandomSpawnPos(serverLevel, centerPosition, searchRadius, 1);
            if (randomSpawnPosition == null) continue;
            return Optional.of(randomSpawnPosition);
        }
        return Optional.empty();
    }
}

