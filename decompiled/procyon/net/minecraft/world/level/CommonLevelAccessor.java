// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;

public interface CommonLevelAccessor extends EntityGetter, LevelReader, LevelSimulatedRW
{
    default <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        return super.getBlockEntity(pos, type);
    }
    
    default List<VoxelShape> getEntityCollisions(final Entity entity, final AABB collisionBox) {
        return super.getEntityCollisions(entity, collisionBox);
    }
    
    default boolean isUnobstructed(final Entity entity, final VoxelShape shape) {
        return super.isUnobstructed(entity, shape);
    }
    
    default BlockPos getHeightmapPos(final Heightmap.Types heightmapType, final BlockPos pos) {
        return super.getHeightmapPos(heightmapType, pos);
    }
}
