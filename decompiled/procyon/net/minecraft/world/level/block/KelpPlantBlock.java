// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class KelpPlantBlock extends GrowingPlantBodyBlock implements LiquidBlockContainer
{
    public static final MapCodec<KelpPlantBlock> CODEC;
    
    public MapCodec<KelpPlantBlock> codec() {
        return KelpPlantBlock.CODEC;
    }
    
    protected KelpPlantBlock(final Properties properties) {
        super(properties, Direction.UP, Shapes.block(), true);
    }
    
    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock)Blocks.KELP;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource(false);
    }
    
    @Override
    protected boolean canAttachTo(final BlockState state) {
        return this.getHeadBlock().canAttachTo(state);
    }
    
    @Override
    public boolean canPlaceLiquid(final LivingEntity owner, final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        return false;
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(KelpPlantBlock::new);
    }
}
