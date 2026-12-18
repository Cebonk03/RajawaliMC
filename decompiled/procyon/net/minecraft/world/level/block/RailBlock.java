// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class RailBlock extends BaseRailBlock
{
    public static final MapCodec<RailBlock> CODEC;
    public static final EnumProperty<RailShape> SHAPE;
    
    public MapCodec<RailBlock> codec() {
        return RailBlock.CODEC;
    }
    
    protected RailBlock(final Properties properties) {
        super(false, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(RailBlock.SHAPE, RailShape.NORTH_SOUTH)).setValue((Property<Comparable>)BaseRailBlock.WATERLOGGED, false));
    }
    
    @Override
    protected void updateState(final BlockState state, final Level level, final BlockPos pos, final Block block) {
        if (block.defaultBlockState().isSignalSource() && new RailState(level, pos, state).countPotentialConnections() == 3) {
            this.updateDir(level, pos, state, false);
        }
    }
    
    @Override
    public Property<RailShape> getShapeProperty() {
        return RailBlock.SHAPE;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        final RailShape railShape = state.getValue(RailBlock.SHAPE);
        final RailShape railShape2 = this.rotate(railShape, rotation);
        return ((StateHolder<O, BlockState>)state).setValue(RailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        final RailShape railShape = state.getValue(RailBlock.SHAPE);
        final RailShape railShape2 = this.mirror(railShape, mirror);
        return ((StateHolder<O, BlockState>)state).setValue(RailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RailBlock.SHAPE, BaseRailBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RailBlock::new);
        SHAPE = BlockStateProperties.RAIL_SHAPE;
    }
}
