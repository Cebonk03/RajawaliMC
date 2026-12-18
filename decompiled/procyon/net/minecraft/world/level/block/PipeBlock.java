// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class PipeBlock extends Block
{
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final BooleanProperty UP;
    public static final BooleanProperty DOWN;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    private final Function<BlockState, VoxelShape> shapes;
    
    protected PipeBlock(final float apothem, final Properties properties) {
        super(properties);
        this.shapes = this.makeShapes(apothem);
    }
    
    @Override
    protected abstract MapCodec<? extends PipeBlock> codec();
    
    private Function<BlockState, VoxelShape> makeShapes(final float apothem) {
        final VoxelShape voxelShape = Block.cube(apothem);
        final Map<Direction, VoxelShape> map = Shapes.rotateAll(Block.boxZ(apothem, 0.0, 8.0));
        return this.getShapeForEachState(state -> {
            VoxelShape voxelShape2 = voxelShape;
            PipeBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, BooleanProperty> entry = iterator.next();
                if (state.getValue((Property<Boolean>)entry.getValue())) {
                    voxelShape2 = Shapes.or(map.get(entry.getKey()), voxelShape2);
                }
            }
            return voxelShape2;
        });
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    static {
        NORTH = BlockStateProperties.NORTH;
        EAST = BlockStateProperties.EAST;
        SOUTH = BlockStateProperties.SOUTH;
        WEST = BlockStateProperties.WEST;
        UP = BlockStateProperties.UP;
        DOWN = BlockStateProperties.DOWN;
        PROPERTY_BY_DIRECTION = ImmutableMap.copyOf((Map<?, ?>)Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.NORTH, PipeBlock.NORTH, Direction.EAST, PipeBlock.EAST, Direction.SOUTH, PipeBlock.SOUTH, Direction.WEST, PipeBlock.WEST, Direction.UP, PipeBlock.UP, (K)Direction.DOWN, PipeBlock.DOWN)));
    }
}
