// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class KelpBlock extends GrowingPlantHeadBlock implements LiquidBlockContainer
{
    public static final MapCodec<KelpBlock> CODEC;
    private static final double GROW_PER_TICK_PROBABILITY = 0.14;
    private static final VoxelShape SHAPE;
    
    public MapCodec<KelpBlock> codec() {
        return KelpBlock.CODEC;
    }
    
    protected KelpBlock(final Properties properties) {
        super(properties, Direction.UP, KelpBlock.SHAPE, true, 0.14);
    }
    
    @Override
    protected boolean canGrowInto(final BlockState state) {
        return state.is(Blocks.WATER);
    }
    
    @Override
    protected Block getBodyBlock() {
        return Blocks.KELP_PLANT;
    }
    
    @Override
    protected boolean canAttachTo(final BlockState state) {
        return !state.is(Blocks.MAGMA_BLOCK);
    }
    
    @Override
    public boolean canPlaceLiquid(final LivingEntity owner, final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        return false;
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return false;
    }
    
    @Override
    protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        return 1;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return (fluidState.is(FluidTags.WATER) && fluidState.getAmount() == 8) ? super.getStateForPlacement(context) : null;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource(false);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(KelpBlock::new);
        SHAPE = Block.column(16.0, 0.0, 9.0);
    }
}
