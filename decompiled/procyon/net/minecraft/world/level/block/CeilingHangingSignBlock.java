// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.phys.shapes.CollisionContext;
import java.util.Optional;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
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
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class CeilingHangingSignBlock extends SignBlock
{
    public static final MapCodec<CeilingHangingSignBlock> CODEC;
    public static final IntegerProperty ROTATION;
    public static final BooleanProperty ATTACHED;
    private static final VoxelShape SHAPE_DEFAULT;
    private static final Map<Integer, VoxelShape> SHAPES;
    
    public MapCodec<CeilingHangingSignBlock> codec() {
        return CeilingHangingSignBlock.CODEC;
    }
    
    public CeilingHangingSignBlock(final WoodType type, final Properties properties) {
        super(type, properties.sound(type.hangingSignSoundType()));
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CeilingHangingSignBlock.ROTATION, 0)).setValue((Property<Comparable>)CeilingHangingSignBlock.ATTACHED, false)).setValue((Property<Comparable>)SignBlock.WATERLOGGED, false));
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final SignBlockEntity signBlockEntity) {
            if (this.shouldTryToChainAnotherHangingSign(player, hitResult, signBlockEntity, stack)) {
                return InteractionResult.PASS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    private boolean shouldTryToChainAnotherHangingSign(final Player player, final BlockHitResult hitResult, final SignBlockEntity sign, final ItemStack stack) {
        return !sign.canExecuteClickCommands(sign.isFacingFrontText(player), player) && stack.getItem() instanceof HangingSignItem && hitResult.getDirection().equals(Direction.DOWN);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN, SupportType.CENTER);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final FluidState fluidState = level.getFluidState(context.getClickedPos());
        final BlockPos blockPos = context.getClickedPos().above();
        final BlockState blockState = level.getBlockState(blockPos);
        final boolean isAllHangingSigns = blockState.is(BlockTags.ALL_HANGING_SIGNS);
        final Direction direction = Direction.fromYRot(context.getRotation());
        boolean flag = !Block.isFaceFull(blockState.getCollisionShape(level, blockPos), Direction.DOWN) || context.isSecondaryUseActive();
        if (isAllHangingSigns && !context.isSecondaryUseActive()) {
            if (blockState.hasProperty(WallHangingSignBlock.FACING)) {
                final Direction direction2 = blockState.getValue(WallHangingSignBlock.FACING);
                if (direction2.getAxis().test(direction)) {
                    flag = false;
                }
            }
            else if (blockState.hasProperty(CeilingHangingSignBlock.ROTATION)) {
                final Optional<Direction> optional = RotationSegment.convertToDirection(blockState.getValue((Property<Integer>)CeilingHangingSignBlock.ROTATION));
                if (optional.isPresent() && optional.get().getAxis().test(direction)) {
                    flag = false;
                }
            }
        }
        final int i = flag ? RotationSegment.convertToSegment(context.getRotation() + 180.0f) : RotationSegment.convertToSegment(direction.getOpposite());
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)CeilingHangingSignBlock.ATTACHED, flag)).setValue((Property<Comparable>)CeilingHangingSignBlock.ROTATION, i)).setValue((Property<Comparable>)SignBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CeilingHangingSignBlock.SHAPES.getOrDefault(state.getValue((Property<Object>)CeilingHangingSignBlock.ROTATION), CeilingHangingSignBlock.SHAPE_DEFAULT);
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return this.getShape(state, level, pos, CollisionContext.empty());
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.UP && !this.canSurvive(state, level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public float getYRotationDegrees(final BlockState state) {
        return RotationSegment.convertToDegrees(state.getValue((Property<Integer>)CeilingHangingSignBlock.ROTATION));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CeilingHangingSignBlock.ROTATION, rotation.rotate(state.getValue((Property<Integer>)CeilingHangingSignBlock.ROTATION), 16));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CeilingHangingSignBlock.ROTATION, mirror.mirror(state.getValue((Property<Integer>)CeilingHangingSignBlock.ROTATION), 16));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CeilingHangingSignBlock.ROTATION, CeilingHangingSignBlock.ATTACHED, SignBlock.WATERLOGGED);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new HangingSignBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return null;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WoodType.CODEC.fieldOf("wood_type").forGetter(SignBlock::type), BlockBehaviour.propertiesCodec()).apply(instance, CeilingHangingSignBlock::new));
        ROTATION = BlockStateProperties.ROTATION_16;
        ATTACHED = BlockStateProperties.ATTACHED;
        SHAPE_DEFAULT = Block.column(10.0, 0.0, 16.0);
        SHAPES = Shapes.rotateHorizontal(Block.column(14.0, 2.0, 0.0, 10.0)).entrySet().stream().collect(Collectors.toMap(entry -> RotationSegment.convertToSegment(entry.getKey()), (Function<? super Object, ? extends VoxelShape>)Map.Entry::getValue));
    }
}
