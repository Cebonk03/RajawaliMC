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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class WallHangingSignBlock extends SignBlock
{
    public static final MapCodec<WallHangingSignBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private static final Map<Direction.Axis, VoxelShape> SHAPES_PLANK;
    private static final Map<Direction.Axis, VoxelShape> SHAPES;
    
    public MapCodec<WallHangingSignBlock> codec() {
        return WallHangingSignBlock.CODEC;
    }
    
    public WallHangingSignBlock(final WoodType type, final Properties properties) {
        super(type, properties.sound(type.hangingSignSoundType()));
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(WallHangingSignBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)SignBlock.WATERLOGGED, false));
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final SignBlockEntity signBlockEntity) {
            if (this.shouldTryToChainAnotherHangingSign(state, player, hitResult, signBlockEntity, stack)) {
                return InteractionResult.PASS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    private boolean shouldTryToChainAnotherHangingSign(final BlockState state, final Player player, final BlockHitResult hitResult, final SignBlockEntity sign, final ItemStack stack) {
        return !sign.canExecuteClickCommands(sign.isFacingFrontText(player), player) && stack.getItem() instanceof HangingSignItem && !this.isHittingEditableSide(hitResult, state);
    }
    
    private boolean isHittingEditableSide(final BlockHitResult hitResult, final BlockState state) {
        return hitResult.getDirection().getAxis() == state.getValue(WallHangingSignBlock.FACING).getAxis();
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return WallHangingSignBlock.SHAPES.get(state.getValue(WallHangingSignBlock.FACING).getAxis());
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return this.getShape(state, level, pos, CollisionContext.empty());
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return WallHangingSignBlock.SHAPES_PLANK.get(state.getValue(WallHangingSignBlock.FACING).getAxis());
    }
    
    public boolean canPlace(final BlockState state, final LevelReader level, final BlockPos pos) {
        final Direction clockWise = state.getValue(WallHangingSignBlock.FACING).getClockWise();
        final Direction counterClockWise = state.getValue(WallHangingSignBlock.FACING).getCounterClockWise();
        return this.canAttachTo(level, state, pos.relative(clockWise), counterClockWise) || this.canAttachTo(level, state, pos.relative(counterClockWise), clockWise);
    }
    
    public boolean canAttachTo(final LevelReader level, final BlockState state, final BlockPos pos, final Direction direction) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.is(BlockTags.WALL_HANGING_SIGNS) ? blockState.getValue(WallHangingSignBlock.FACING).getAxis().test(state.getValue(WallHangingSignBlock.FACING)) : blockState.isFaceSturdy(level, pos, direction, SupportType.FULL);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = this.defaultBlockState();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final LevelReader level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        for (final Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal() && !direction.getAxis().test(context.getClickedFace())) {
                final Direction opposite = direction.getOpposite();
                blockState = ((StateHolder<O, BlockState>)blockState).setValue(WallHangingSignBlock.FACING, opposite);
                if (blockState.canSurvive(level, clickedPos) && this.canPlace(blockState, level, clickedPos)) {
                    return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SignBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction.getAxis() == state.getValue(WallHangingSignBlock.FACING).getClockWise().getAxis() && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public float getYRotationDegrees(final BlockState state) {
        return state.getValue(WallHangingSignBlock.FACING).toYRot();
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(WallHangingSignBlock.FACING, rotation.rotate(state.getValue(WallHangingSignBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(WallHangingSignBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WallHangingSignBlock.FACING, SignBlock.WATERLOGGED);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new HangingSignBlockEntity(pos, state);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return null;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WoodType.CODEC.fieldOf("wood_type").forGetter(SignBlock::type), BlockBehaviour.propertiesCodec()).apply(instance, WallHangingSignBlock::new));
        FACING = HorizontalDirectionalBlock.FACING;
        SHAPES_PLANK = Shapes.rotateHorizontalAxis(Block.column(16.0, 4.0, 14.0, 16.0));
        SHAPES = Shapes.rotateHorizontalAxis(Shapes.or(WallHangingSignBlock.SHAPES_PLANK.get(Direction.Axis.Z), Block.column(14.0, 2.0, 0.0, 10.0)));
    }
}
