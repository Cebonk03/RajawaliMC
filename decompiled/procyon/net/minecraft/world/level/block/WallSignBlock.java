// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class WallSignBlock extends SignBlock
{
    public static final MapCodec<WallSignBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    public MapCodec<WallSignBlock> codec() {
        return WallSignBlock.CODEC;
    }
    
    public WallSignBlock(final WoodType type, final Properties properties) {
        super(type, properties.sound(type.soundType()));
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(WallSignBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)SignBlock.WATERLOGGED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return WallSignBlock.SHAPES.get(state.getValue(WallSignBlock.FACING));
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.relative(state.getValue(WallSignBlock.FACING).getOpposite())).isSolid();
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = this.defaultBlockState();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction[] nearestLookingDirections2;
        final Direction[] nearestLookingDirections = nearestLookingDirections2 = context.getNearestLookingDirections();
        for (final Direction direction : nearestLookingDirections2) {
            if (direction.getAxis().isHorizontal()) {
                final Direction opposite = direction.getOpposite();
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(WallSignBlock.FACING, opposite);
                if (blockState.canSurvive(level, clickedPos)) {
                    return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SignBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getOpposite() == state.getValue(WallSignBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public float getYRotationDegrees(final BlockState state) {
        return state.getValue(WallSignBlock.FACING).toYRot();
    }
    
    @Override
    public Vec3 getSignHitboxCenterPosition(final BlockState state) {
        return WallSignBlock.SHAPES.get(state.getValue(WallSignBlock.FACING)).bounds().getCenter();
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(WallSignBlock.FACING, rotation.rotate(state.getValue(WallSignBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(WallSignBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WallSignBlock.FACING, SignBlock.WATERLOGGED);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WoodType.CODEC.fieldOf("wood_type").forGetter(SignBlock::type), BlockBehaviour.propertiesCodec()).apply(instance, WallSignBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 4.5, 12.5, 14.0, 16.0));
    }
}
