// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.piston;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.DirectionalBlock;

public class PistonHeadBlock extends DirectionalBlock
{
    public static final MapCodec<PistonHeadBlock> CODEC;
    public static final EnumProperty<PistonType> TYPE;
    public static final BooleanProperty SHORT;
    public static final int PLATFORM_THICKNESS = 4;
    private static final VoxelShape SHAPE_PLATFORM;
    private static final Map<Direction, VoxelShape> SHAPES_SHORT;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    @Override
    protected MapCodec<PistonHeadBlock> codec() {
        return PistonHeadBlock.CODEC;
    }
    
    public PistonHeadBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DirectionalBlock.FACING, Direction.NORTH)).setValue(PistonHeadBlock.TYPE, PistonType.DEFAULT)).setValue((Property<Comparable>)PistonHeadBlock.SHORT, false));
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return (state.getValue((Property<Boolean>)PistonHeadBlock.SHORT) ? PistonHeadBlock.SHAPES_SHORT : PistonHeadBlock.SHAPES).get(state.getValue(DirectionalBlock.FACING));
    }
    
    private boolean isFittingBase(final BlockState baseState, final BlockState extendedState) {
        final Block block = (baseState.getValue(PistonHeadBlock.TYPE) == PistonType.DEFAULT) ? Blocks.PISTON : Blocks.STICKY_PISTON;
        return extendedState.is(block) && extendedState.getValue((Property<Boolean>)PistonBaseBlock.EXTENDED) && extendedState.getValue(DirectionalBlock.FACING) == baseState.getValue(DirectionalBlock.FACING);
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide() && player.preventsBlockDrops()) {
            final BlockPos blockPos = pos.relative(state.getValue(DirectionalBlock.FACING).getOpposite());
            if (this.isFittingBase(state, level.getBlockState(blockPos))) {
                level.destroyBlock(blockPos, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        final BlockPos blockPos = pos.relative(state.getValue(DirectionalBlock.FACING).getOpposite());
        if (this.isFittingBase(state, level.getBlockState(blockPos))) {
            level.destroyBlock(blockPos, true);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getOpposite() == state.getValue(DirectionalBlock.FACING) && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.relative(state.getValue(DirectionalBlock.FACING).getOpposite()));
        return this.isFittingBase(state, blockState) || (blockState.is(Blocks.MOVING_PISTON) && blockState.getValue(DirectionalBlock.FACING) == state.getValue(DirectionalBlock.FACING));
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (state.canSurvive(level, pos)) {
            level.neighborChanged(pos.relative(state.getValue(DirectionalBlock.FACING).getOpposite()), neighborBlock, ExperimentalRedstoneUtils.withFront(orientation, state.getValue(DirectionalBlock.FACING).getOpposite()));
        }
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack((state.getValue(PistonHeadBlock.TYPE) == PistonType.STICKY) ? Blocks.STICKY_PISTON : Blocks.PISTON);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(DirectionalBlock.FACING, rotation.rotate(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(DirectionalBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalBlock.FACING, PistonHeadBlock.TYPE, PistonHeadBlock.SHORT);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(PistonHeadBlock::new);
        TYPE = BlockStateProperties.PISTON_TYPE;
        SHORT = BlockStateProperties.SHORT;
        SHAPE_PLATFORM = Block.boxZ(16.0, 0.0, 4.0);
        SHAPES_SHORT = Shapes.rotateAll(Shapes.or(PistonHeadBlock.SHAPE_PLATFORM, Block.boxZ(4.0, 4.0, 16.0)));
        SHAPES = Shapes.rotateAll(Shapes.or(PistonHeadBlock.SHAPE_PLATFORM, Block.boxZ(4.0, 4.0, 20.0)));
    }
}
