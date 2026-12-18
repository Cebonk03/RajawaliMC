// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;

public interface LiquidBlockContainer
{
    boolean canPlaceLiquid(final LivingEntity p0, final BlockGetter p1, final BlockPos p2, final BlockState p3, final Fluid p4);
    
    boolean placeLiquid(final LevelAccessor p0, final BlockPos p1, final BlockState p2, final FluidState p3);
}
