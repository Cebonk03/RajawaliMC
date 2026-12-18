// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class SnowyDirtBlock extends Block
{
    public static final MapCodec<SnowyDirtBlock> CODEC;
    public static final BooleanProperty SNOWY;
    
    @Override
    protected MapCodec<? extends SnowyDirtBlock> codec() {
        return SnowyDirtBlock.CODEC;
    }
    
    protected SnowyDirtBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SnowyDirtBlock.SNOWY, false));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.UP) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SnowyDirtBlock.SNOWY, isSnowySetting(neighborState)) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().above());
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)SnowyDirtBlock.SNOWY, isSnowySetting(blockState));
    }
    
    protected static boolean isSnowySetting(final BlockState state) {
        return state.is(BlockTags.SNOW);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SnowyDirtBlock.SNOWY);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SnowyDirtBlock::new);
        SNOWY = BlockStateProperties.SNOWY;
    }
}
