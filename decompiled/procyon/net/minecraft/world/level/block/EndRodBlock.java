// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class EndRodBlock extends RodBlock
{
    public static final MapCodec<EndRodBlock> CODEC;
    
    public MapCodec<EndRodBlock> codec() {
        return EndRodBlock.CODEC;
    }
    
    protected EndRodBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DirectionalBlock.FACING, Direction.UP));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction clickedFace = context.getClickedFace();
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(clickedFace.getOpposite()));
        return (blockState.is(this) && blockState.getValue(DirectionalBlock.FACING) == clickedFace) ? ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, clickedFace.getOpposite()) : ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, clickedFace);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final Direction direction = state.getValue(DirectionalBlock.FACING);
        final double d = pos.getX() + 0.55 - random.nextFloat() * 0.1f;
        final double d2 = pos.getY() + 0.55 - random.nextFloat() * 0.1f;
        final double d3 = pos.getZ() + 0.55 - random.nextFloat() * 0.1f;
        final double d4 = 0.4f - (random.nextFloat() + random.nextFloat()) * 0.4f;
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.END_ROD, d + direction.getStepX() * d4, d2 + direction.getStepY() * d4, d3 + direction.getStepZ() * d4, random.nextGaussian() * 0.005, random.nextGaussian() * 0.005, random.nextGaussian() * 0.005);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalBlock.FACING);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(EndRodBlock::new);
    }
}
