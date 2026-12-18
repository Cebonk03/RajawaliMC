// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.stats.Stats;
import net.minecraft.world.MenuProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import io.papermc.paper.event.player.PlayerInsertLecternBookEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class LecternBlock extends BaseEntityBlock
{
    public static final MapCodec<LecternBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty HAS_BOOK;
    private static final VoxelShape SHAPE_COLLISION;
    private static final Map<Direction, VoxelShape> SHAPES;
    private static final int PAGE_CHANGE_IMPULSE_TICKS = 2;
    
    public MapCodec<LecternBlock> codec() {
        return LecternBlock.CODEC;
    }
    
    protected LecternBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(LecternBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)LecternBlock.POWERED, false)).setValue((Property<Comparable>)LecternBlock.HAS_BOOK, false));
    }
    
    @Override
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return LecternBlock.SHAPE_COLLISION;
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Level level = context.getLevel();
        final ItemStack itemInHand = context.getItemInHand();
        final Player player = context.getPlayer();
        boolean flag = false;
        if (!level.isClientSide() && player != null && player.canUseGameMasterBlocks()) {
            final TypedEntityData<BlockEntityType<?>> typedEntityData = itemInHand.get((DataComponentType<? extends TypedEntityData<BlockEntityType<?>>>)DataComponents.BLOCK_ENTITY_DATA);
            if (typedEntityData != null && typedEntityData.contains("Book")) {
                flag = true;
            }
        }
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(LecternBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue((Property<Comparable>)LecternBlock.HAS_BOOK, flag);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return LecternBlock.SHAPE_COLLISION;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return LecternBlock.SHAPES.get(state.getValue(LecternBlock.FACING));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(LecternBlock.FACING, rotation.rotate(state.getValue(LecternBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(LecternBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LecternBlock.FACING, LecternBlock.POWERED, LecternBlock.HAS_BOOK);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new LecternBlockEntity(pos, state);
    }
    
    public static boolean tryPlaceBook(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState state, final ItemStack stack) {
        if (!state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK)) {
            if (!level.isClientSide()) {
                placeBook(entity, level, pos, state, stack);
            }
            return true;
        }
        return false;
    }
    
    private static void placeBook(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState state, final ItemStack stack) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final LecternBlockEntity lecternBlockEntity) {
            ItemStack eventSourcedBookStack = null;
            if (entity instanceof final ServerPlayer serverPlayer) {
                final PlayerInsertLecternBookEvent event = new PlayerInsertLecternBookEvent(serverPlayer.getBukkitEntity(), CraftBlock.at(level, pos), CraftItemStack.asCraftMirror(stack.copyWithCount(1)));
                if (!event.callEvent()) {
                    return;
                }
                eventSourcedBookStack = CraftItemStack.unwrap(event.getBook());
            }
            if (eventSourcedBookStack == null) {
                eventSourcedBookStack = stack.consumeAndReturn(1, entity);
            }
            else {
                stack.consume(1, entity);
            }
            lecternBlockEntity.setBook(eventSourcedBookStack);
            resetBookState(entity, level, pos, state, true);
            level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    public static void resetBookState(final Entity entity, final Level level, final BlockPos pos, final BlockState state, final boolean hasBook) {
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LecternBlock.POWERED, false)).setValue((Property<Comparable>)LecternBlock.HAS_BOOK, hasBook);
        level.setBlock(pos, blockState, 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
        updateBelow(level, pos, state);
    }
    
    public static void signalPageChange(final Level level, final BlockPos pos, final BlockState state) {
        changePowered(level, pos, state, true);
        level.scheduleTick(pos, state.getBlock(), 2);
        level.levelEvent(1043, pos, 0);
    }
    
    private static void changePowered(final Level level, final BlockPos pos, final BlockState state, final boolean powered) {
        final int currentRedstoneLevel = state.getValue((Property<Boolean>)LecternBlock.POWERED) ? 15 : 0;
        final int targetRedstoneLevel = powered ? 15 : 0;
        if (currentRedstoneLevel != targetRedstoneLevel) {
            final BlockRedstoneEvent event = CraftEventFactory.callRedstoneChange(level, pos, currentRedstoneLevel, targetRedstoneLevel);
            if (event.getNewCurrent() != targetRedstoneLevel) {
                return;
            }
        }
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LecternBlock.POWERED, powered), 3);
        updateBelow(level, pos, state);
    }
    
    private static void updateBelow(final Level level, final BlockPos pos, final BlockState state) {
        final Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, state.getValue(LecternBlock.FACING).getOpposite(), Direction.UP);
        level.updateNeighborsAt(pos.below(), state.getBlock(), orientation);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        changePowered(level, pos, state, false);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (state.getValue((Property<Boolean>)LecternBlock.POWERED)) {
            updateBelow(level, pos, state);
        }
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Boolean>)LecternBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (side == Direction.UP && state.getValue((Property<Boolean>)LecternBlock.POWERED)) ? 15 : 0;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK)) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final LecternBlockEntity lecternBlockEntity) {
                return lecternBlockEntity.getRedstoneSignal();
            }
        }
        return 0;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (stack.is(ItemTags.LECTERN_BOOKS)) {
            return tryPlaceBook(player, level, pos, state, stack) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return (stack.isEmpty() && hand == InteractionHand.MAIN_HAND) ? InteractionResult.PASS : InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK)) {
            if (!level.isClientSide()) {
                this.openScreen(level, pos, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
    
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return state.getValue((Property<Boolean>)LecternBlock.HAS_BOOK) ? super.getMenuProvider(state, level, pos) : null;
    }
    
    private void openScreen(final Level level, final BlockPos pos, final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final LecternBlockEntity lecternBlockEntity) {
            if (player.openMenu(lecternBlockEntity).isPresent()) {
                player.awardStat(Stats.INTERACT_WITH_LECTERN);
            }
        }
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LecternBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        POWERED = BlockStateProperties.POWERED;
        HAS_BOOK = BlockStateProperties.HAS_BOOK;
        SHAPE_COLLISION = Shapes.or(Block.column(16.0, 0.0, 2.0), Block.column(8.0, 2.0, 14.0));
        SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.boxZ(16.0, 10.0, 14.0, 1.0, 5.333333), Block.boxZ(16.0, 12.0, 16.0, 5.333333, 9.666667), Block.boxZ(16.0, 14.0, 18.0, 9.666667, 14.0), LecternBlock.SHAPE_COLLISION));
    }
}
