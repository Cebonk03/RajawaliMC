// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.util.OptimizedPoweredRails;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class PoweredRailBlock extends BaseRailBlock
{
    public static final MapCodec<PoweredRailBlock> CODEC;
    public static final EnumProperty<RailShape> SHAPE;
    public static final BooleanProperty POWERED;
    
    public MapCodec<PoweredRailBlock> codec() {
        return PoweredRailBlock.CODEC;
    }
    
    protected PoweredRailBlock(final Properties properties) {
        super(true, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(PoweredRailBlock.SHAPE, RailShape.NORTH_SOUTH)).setValue((Property<Comparable>)PoweredRailBlock.POWERED, false)).setValue((Property<Comparable>)BaseRailBlock.WATERLOGGED, false));
    }
    
    public boolean findPoweredRailSignal(final Level level, final BlockPos pos, final BlockState state, final boolean searchForward, final int recursionCount) {
        if (recursionCount >= 8) {
            return false;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean flag = true;
        RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
        switch (railShape) {
            case NORTH_SOUTH: {
                if (searchForward) {
                    ++z;
                    break;
                }
                --z;
                break;
            }
            case EAST_WEST: {
                if (searchForward) {
                    --x;
                    break;
                }
                ++x;
                break;
            }
            case ASCENDING_EAST: {
                if (searchForward) {
                    --x;
                }
                else {
                    ++x;
                    ++y;
                    flag = false;
                }
                railShape = RailShape.EAST_WEST;
                break;
            }
            case ASCENDING_WEST: {
                if (searchForward) {
                    --x;
                    ++y;
                    flag = false;
                }
                else {
                    ++x;
                }
                railShape = RailShape.EAST_WEST;
                break;
            }
            case ASCENDING_NORTH: {
                if (searchForward) {
                    ++z;
                }
                else {
                    --z;
                    ++y;
                    flag = false;
                }
                railShape = RailShape.NORTH_SOUTH;
                break;
            }
            case ASCENDING_SOUTH: {
                if (searchForward) {
                    ++z;
                    ++y;
                    flag = false;
                }
                else {
                    --z;
                }
                railShape = RailShape.NORTH_SOUTH;
                break;
            }
        }
        return this.isSameRailWithPower(level, new BlockPos(x, y, z), searchForward, recursionCount, railShape) || (flag && this.isSameRailWithPower(level, new BlockPos(x, y - 1, z), searchForward, recursionCount, railShape));
    }
    
    protected boolean isSameRailWithPower(final Level level, final BlockPos state, final boolean searchForward, final int recursionCount, final RailShape shape) {
        final BlockState blockState = level.getBlockState(state);
        if (!blockState.is(this)) {
            return false;
        }
        final RailShape railShape = blockState.getValue(PoweredRailBlock.SHAPE);
        return (shape != RailShape.EAST_WEST || (railShape != RailShape.NORTH_SOUTH && railShape != RailShape.ASCENDING_NORTH && railShape != RailShape.ASCENDING_SOUTH)) && (shape != RailShape.NORTH_SOUTH || (railShape != RailShape.EAST_WEST && railShape != RailShape.ASCENDING_EAST && railShape != RailShape.ASCENDING_WEST)) && blockState.getValue((Property<Boolean>)PoweredRailBlock.POWERED) && (level.hasNeighborSignal(state) || this.findPoweredRailSignal(level, state, blockState, searchForward, recursionCount + 1));
    }
    
    @Override
    protected void updateState(final BlockState state, final Level level, final BlockPos pos, final Block block) {
        if (UniverseConfig.optimiseRails) {
            OptimizedPoweredRails.updateState(this, state, level, pos);
            return;
        }
        final boolean poweredValue = state.getValue((Property<Boolean>)PoweredRailBlock.POWERED);
        final boolean flag = level.hasNeighborSignal(pos) || this.findPoweredRailSignal(level, pos, state, true, 0) || this.findPoweredRailSignal(level, pos, state, false, 0);
        if (flag != poweredValue) {
            final int power = flag ? 15 : 0;
            final int newPower = CraftEventFactory.callRedstoneChange(level, pos, power, 15 - power).getNewCurrent();
            if (newPower == power) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)PoweredRailBlock.POWERED, flag), 3);
            level.updateNeighborsAt(pos.below(), this);
            if (state.getValue(PoweredRailBlock.SHAPE).isSlope()) {
                level.updateNeighborsAt(pos.above(), this);
            }
        }
    }
    
    @Override
    public Property<RailShape> getShapeProperty() {
        return PoweredRailBlock.SHAPE;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        final RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
        final RailShape railShape2 = this.rotate(railShape, rotation);
        return ((StateHolder<O, BlockState>)state).setValue(PoweredRailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        final RailShape railShape = state.getValue(PoweredRailBlock.SHAPE);
        final RailShape railShape2 = this.mirror(railShape, mirror);
        return ((StateHolder<O, BlockState>)state).setValue(PoweredRailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PoweredRailBlock.SHAPE, PoweredRailBlock.POWERED, BaseRailBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PoweredRailBlock::new);
        SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
        POWERED = BlockStateProperties.POWERED;
    }
}
