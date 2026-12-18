// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class RedstoneWallTorchBlock extends RedstoneTorchBlock
{
    public static final MapCodec<RedstoneWallTorchBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty LIT;
    
    @Override
    public MapCodec<RedstoneWallTorchBlock> codec() {
        return RedstoneWallTorchBlock.CODEC;
    }
    
    protected RedstoneWallTorchBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(RedstoneWallTorchBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)RedstoneWallTorchBlock.LIT, true));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return WallTorchBlock.getShape(state);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return WallTorchBlock.canSurvive(level, pos, state.getValue(RedstoneWallTorchBlock.FACING));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getOpposite() == state.getValue(RedstoneWallTorchBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : state;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState stateForPlacement = Blocks.WALL_TORCH.getStateForPlacement(context);
        return (stateForPlacement == null) ? null : ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(RedstoneWallTorchBlock.FACING, (Direction)stateForPlacement.getValue((Property<V>)RedstoneWallTorchBlock.FACING));
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)RedstoneWallTorchBlock.LIT)) {
            final Direction opposite = state.getValue(RedstoneWallTorchBlock.FACING).getOpposite();
            final double d = 0.27;
            final double d2 = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2 + 0.27 * opposite.getStepX();
            final double d3 = pos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2 + 0.22;
            final double d4 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2 + 0.27 * opposite.getStepZ();
            level.addParticle(DustParticleOptions.REDSTONE, d2, d3, d4, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    protected boolean hasNeighborSignal(final Level level, final BlockPos pos, final BlockState state) {
        final Direction opposite = state.getValue(RedstoneWallTorchBlock.FACING).getOpposite();
        return level.hasSignal(pos.relative(opposite), opposite);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (state.getValue((Property<Boolean>)RedstoneWallTorchBlock.LIT) && state.getValue(RedstoneWallTorchBlock.FACING) != side) ? 15 : 0;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(RedstoneWallTorchBlock.FACING, rotation.rotate(state.getValue(RedstoneWallTorchBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(RedstoneWallTorchBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RedstoneWallTorchBlock.FACING, RedstoneWallTorchBlock.LIT);
    }
    
    @Override
    protected Orientation randomOrientation(final Level level, final BlockState state) {
        return ExperimentalRedstoneUtils.initialOrientation(level, state.getValue(RedstoneWallTorchBlock.FACING).getOpposite(), Direction.UP);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RedstoneWallTorchBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        LIT = RedstoneTorchBlock.LIT;
    }
}
