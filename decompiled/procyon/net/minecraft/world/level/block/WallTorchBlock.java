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
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class WallTorchBlock extends TorchBlock
{
    public static final MapCodec<WallTorchBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    @Override
    public MapCodec<WallTorchBlock> codec() {
        return WallTorchBlock.CODEC;
    }
    
    protected WallTorchBlock(final SimpleParticleType flameParticle, final Properties properties) {
        super(flameParticle, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(WallTorchBlock.FACING, Direction.NORTH));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getShape(state);
    }
    
    public static VoxelShape getShape(final BlockState state) {
        return WallTorchBlock.SHAPES.get(state.getValue(WallTorchBlock.FACING));
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canSurvive(level, pos, state.getValue(WallTorchBlock.FACING));
    }
    
    public static boolean canSurvive(final LevelReader level, final BlockPos pos, final Direction facing) {
        final BlockPos blockPos = pos.relative(facing.getOpposite());
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.isFaceSturdy(level, blockPos, facing);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = this.defaultBlockState();
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final Direction[] nearestLookingDirections2;
        final Direction[] nearestLookingDirections = nearestLookingDirections2 = context.getNearestLookingDirections();
        for (final Direction direction : nearestLookingDirections2) {
            if (direction.getAxis().isHorizontal()) {
                final Direction opposite = direction.getOpposite();
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(WallTorchBlock.FACING, opposite);
                if (blockState.canSurvive(level, clickedPos)) {
                    return blockState;
                }
            }
        }
        return null;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getOpposite() == state.getValue(WallTorchBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : state;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final Direction direction = state.getValue(WallTorchBlock.FACING);
        final double d = pos.getX() + 0.5;
        final double d2 = pos.getY() + 0.7;
        final double d3 = pos.getZ() + 0.5;
        final double d4 = 0.22;
        final double d5 = 0.27;
        final Direction opposite = direction.getOpposite();
        level.addParticle(ParticleTypes.SMOKE, d + 0.27 * opposite.getStepX(), d2 + 0.22, d3 + 0.27 * opposite.getStepZ(), 0.0, 0.0, 0.0);
        level.addParticle(super.flameParticle, d + 0.27 * opposite.getStepX(), d2 + 0.22, d3 + 0.27 * opposite.getStepZ(), 0.0, 0.0, 0.0);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(WallTorchBlock.FACING, rotation.rotate(state.getValue(WallTorchBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(WallTorchBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WallTorchBlock.FACING);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TorchBlock.PARTICLE_OPTIONS_FIELD.forGetter(wallTorchBlock -> wallTorchBlock.flameParticle), BlockBehaviour.propertiesCodec()).apply(instance, WallTorchBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES = Shapes.rotateHorizontal(Block.boxZ(5.0, 3.0, 13.0, 11.0, 16.0));
    }
}
