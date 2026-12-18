// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Optional;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

public interface LevelSimulatedReader
{
    boolean isStateAtPosition(final BlockPos p0, final Predicate<BlockState> p1);
    
    boolean isFluidAtPosition(final BlockPos p0, final Predicate<FluidState> p1);
    
     <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos p0, final BlockEntityType<T> p1);
    
    BlockPos getHeightmapPos(final Heightmap.Types p0, final BlockPos p1);
}
