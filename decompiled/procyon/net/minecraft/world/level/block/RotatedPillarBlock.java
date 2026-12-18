// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class RotatedPillarBlock extends Block
{
    public static final MapCodec<RotatedPillarBlock> CODEC;
    public static final EnumProperty<Direction.Axis> AXIS;
    
    public MapCodec<? extends RotatedPillarBlock> codec() {
        return RotatedPillarBlock.CODEC;
    }
    
    public RotatedPillarBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return rotatePillar(state, rotation);
    }
    
    public static BlockState rotatePillar(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90: {
                switch (state.getValue(RotatedPillarBlock.AXIS)) {
                    case X: {
                        return ((StateHolder<O, BlockState>)state).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
                    }
                    case Z: {
                        return ((StateHolder<O, BlockState>)state).setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
                    }
                    default: {
                        return state;
                    }
                }
                break;
            }
            default: {
                return state;
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RotatedPillarBlock.AXIS);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RotatedPillarBlock.AXIS, context.getClickedFace().getAxis());
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RotatedPillarBlock::new);
        AXIS = BlockStateProperties.AXIS;
    }
}
