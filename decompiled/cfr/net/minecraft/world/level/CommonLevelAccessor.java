/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public interface CommonLevelAccessor
extends EntityGetter,
LevelReader,
LevelSimulatedRW {
    @Override
    default public <T extends BlockEntity> Optional<T> getBlockEntity(BlockPos pos, BlockEntityType<T> type) {
        return LevelReader.super.getBlockEntity(pos, type);
    }

    @Override
    default public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB collisionBox) {
        return EntityGetter.super.getEntityCollisions(entity, collisionBox);
    }

    @Override
    default public boolean isUnobstructed(@Nullable Entity entity, VoxelShape shape) {
        return EntityGetter.super.isUnobstructed(entity, shape);
    }

    @Override
    default public BlockPos getHeightmapPos(Heightmap.Types heightmapType, BlockPos pos) {
        return LevelReader.super.getHeightmapPos(heightmapType, pos);
    }
}

