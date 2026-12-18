// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.feline.Cat;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Objects;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import java.util.function.BiPredicate;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.stats.Stats;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.stats.Stat;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.function.Supplier;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import java.util.Map;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class ChestBlock extends AbstractChestBlock<ChestBlockEntity> implements SimpleWaterloggedBlock
{
    public static final MapCodec<ChestBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<ChestType> TYPE;
    public static final BooleanProperty WATERLOGGED;
    public static final int EVENT_SET_OPEN_COUNT = 1;
    private static final VoxelShape SHAPE;
    private static final Map<Direction, VoxelShape> HALF_SHAPES;
    private final SoundEvent openSound;
    private final SoundEvent closeSound;
    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<Container>> CHEST_COMBINER;
    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Container> NULLABLE_CHEST_COMBINER;
    public static DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>> MENU_PROVIDER_COMBINER;
    
    public MapCodec<? extends ChestBlock> codec() {
        return ChestBlock.CODEC;
    }
    
    protected ChestBlock(final Supplier<BlockEntityType<? extends ChestBlockEntity>> blockEntityType, final SoundEvent openSound, final SoundEvent closeSound, final Properties properties) {
        super(properties, blockEntityType);
        this.openSound = openSound;
        this.closeSound = closeSound;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(ChestBlock.FACING, Direction.NORTH)).setValue(ChestBlock.TYPE, ChestType.SINGLE)).setValue((Property<Comparable>)ChestBlock.WATERLOGGED, false));
    }
    
    public static DoubleBlockCombiner.BlockType getBlockType(final BlockState state) {
        final ChestType chestType = state.getValue(ChestBlock.TYPE);
        if (chestType == ChestType.SINGLE) {
            return DoubleBlockCombiner.BlockType.SINGLE;
        }
        return (chestType == ChestType.RIGHT) ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)ChestBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (this.chestCanConnectTo(neighborState) && direction.getAxis().isHorizontal()) {
            final ChestType chestType = neighborState.getValue(ChestBlock.TYPE);
            if (state.getValue(ChestBlock.TYPE) == ChestType.SINGLE && chestType != ChestType.SINGLE && state.getValue(ChestBlock.FACING) == neighborState.getValue(ChestBlock.FACING) && getConnectedDirection(neighborState) == direction.getOpposite()) {
                this.scheduleTickToDirty(level, pos);
                return ((StateHolder<O, BlockState>)state).setValue(ChestBlock.TYPE, chestType.getOpposite());
            }
        }
        else if (getConnectedDirection(state) == direction) {
            this.scheduleTickToDirty(level, pos);
            return ((StateHolder<O, BlockState>)state).setValue(ChestBlock.TYPE, ChestType.SINGLE);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    public boolean chestCanConnectTo(final BlockState state) {
        return state.is(this);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return switch (state.getValue(ChestBlock.TYPE)) {
            default -> throw new MatchException(null, null);
            case SINGLE -> ChestBlock.SHAPE;
            case LEFT,  RIGHT -> ChestBlock.HALF_SHAPES.get(getConnectedDirection(state));
        };
    }
    
    public static Direction getConnectedDirection(final BlockState state) {
        final Direction direction = state.getValue(ChestBlock.FACING);
        return (state.getValue(ChestBlock.TYPE) == ChestType.LEFT) ? direction.getClockWise() : direction.getCounterClockWise();
    }
    
    public static BlockPos getConnectedBlockPos(final BlockPos pos, final BlockState state) {
        final Direction connectedDirection = getConnectedDirection(state);
        return pos.relative(connectedDirection);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        ChestType chestType = ChestType.SINGLE;
        Direction opposite = context.getHorizontalDirection().getOpposite();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean isSecondaryUseActive = context.isSecondaryUseActive();
        final Direction clickedFace = context.getClickedFace();
        if (clickedFace.getAxis().isHorizontal() && isSecondaryUseActive) {
            final Direction direction = this.candidatePartnerFacing(context.getLevel(), context.getClickedPos(), clickedFace.getOpposite());
            if (direction != null && direction.getAxis() != clickedFace.getAxis()) {
                opposite = direction;
                chestType = ((direction.getCounterClockWise() == clickedFace.getOpposite()) ? ChestType.RIGHT : ChestType.LEFT);
            }
        }
        if (chestType == ChestType.SINGLE && !isSecondaryUseActive) {
            chestType = this.getChestType(context.getLevel(), context.getClickedPos(), opposite);
        }
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(ChestBlock.FACING, opposite)).setValue(ChestBlock.TYPE, chestType)).setValue((Property<Comparable>)ChestBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    protected ChestType getChestType(final Level level, final BlockPos pos, final Direction direction) {
        if (direction == this.candidatePartnerFacing(level, pos, direction.getClockWise())) {
            return ChestType.LEFT;
        }
        return (direction == this.candidatePartnerFacing(level, pos, direction.getCounterClockWise())) ? ChestType.RIGHT : ChestType.SINGLE;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)ChestBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    private Direction candidatePartnerFacing(final Level level, final BlockPos pos, final Direction direction) {
        final BlockState blockState = level.getBlockState(pos.relative(direction));
        return (this.chestCanConnectTo(blockState) && blockState.getValue(ChestBlock.TYPE) == ChestType.SINGLE) ? blockState.getValue(ChestBlock.FACING) : null;
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (level instanceof final ServerLevel serverLevel) {
            final MenuProvider menuProvider = this.getMenuProvider(state, level, pos);
            if (menuProvider != null && player.openMenu(menuProvider).isPresent()) {
                player.awardStat(this.getOpenChestStat());
                PiglinAi.angerNearbyPiglins(serverLevel, player, true);
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    protected Stat<Identifier> getOpenChestStat() {
        return Stats.CUSTOM.get(Stats.OPEN_CHEST);
    }
    
    public BlockEntityType<? extends ChestBlockEntity> blockEntityType() {
        return (BlockEntityType)super.blockEntityType.get();
    }
    
    public static Container getContainer(final ChestBlock chest, final BlockState state, final Level level, final BlockPos pos, final boolean override) {
        return chest.combine(state, level, pos, override).apply(ChestBlock.NULLABLE_CHEST_COMBINER);
    }
    
    @Override
    public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(final BlockState state, final Level level, final BlockPos pos, final boolean override) {
        BiPredicate<LevelAccessor, BlockPos> biPredicate;
        if (override) {
            biPredicate = ((levelAccessor, blockPos) -> false);
        }
        else {
            biPredicate = ChestBlock::isChestBlockedAt;
        }
        return DoubleBlockCombiner.combineWithNeigbour((BlockEntityType<? extends ChestBlockEntity>)super.blockEntityType.get(), ChestBlock::getBlockType, ChestBlock::getConnectedDirection, ChestBlock.FACING, state, level, pos, biPredicate);
    }
    
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return this.getMenuProvider(state, level, pos, false);
    }
    
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos, final boolean ignoreObstructions) {
        return this.combine(state, level, pos, ignoreObstructions).apply(ChestBlock.MENU_PROVIDER_COMBINER).orElse(null);
    }
    
    public static DoubleBlockCombiner.Combiner<ChestBlockEntity, Float2FloatFunction> opennessCombiner(final LidBlockEntity lid) {
        return new DoubleBlockCombiner.Combiner<ChestBlockEntity, Float2FloatFunction>() {
            @Override
            public Float2FloatFunction acceptDouble(final ChestBlockEntity first, final ChestBlockEntity second) {
                return partialTick -> Math.max(first.getOpenNess(partialTick), second.getOpenNess(partialTick));
            }
            
            @Override
            public Float2FloatFunction acceptSingle(final ChestBlockEntity single) {
                Objects.requireNonNull(single);
                return single::getOpenNess;
            }
            
            @Override
            public Float2FloatFunction acceptNone() {
                final LidBlockEntity val$lid = lid;
                Objects.requireNonNull(val$lid);
                return val$lid::getOpenNess;
            }
        };
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ChestBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? BaseEntityBlock.createTickerHelper(blockEntityType, this.blockEntityType(), ChestBlockEntity::lidAnimateTick) : null;
    }
    
    public static boolean isChestBlockedAt(final LevelAccessor level, final BlockPos pos) {
        return isBlockedChestByBlock(level, pos) || isCatSittingOnChest(level, pos);
    }
    
    public static boolean isBlockedChestByBlock(final BlockGetter level, final BlockPos pos) {
        if (level instanceof final Level level2) {
            if (UniverseConfig.openChestWithBlockOnTop) {
                return false;
            }
        }
        final BlockPos blockPos = pos.above();
        return level.getBlockState(blockPos).isRedstoneConductor(level, blockPos);
    }
    
    private static boolean isCatSittingOnChest(final LevelAccessor level, final BlockPos pos) {
        if (level.getMinecraftWorld().paperConfig().entities.behavior.disableChestCatDetection) {
            return false;
        }
        final List<Cat> entitiesOfClass = level.getEntitiesOfClass(Cat.class, new AABB(pos.getX(), pos.getY() + 1, pos.getZ(), pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1));
        if (!entitiesOfClass.isEmpty()) {
            for (final Cat cat : entitiesOfClass) {
                if (cat.isInSittingPose()) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromContainer(getContainer(this, state, level, pos, false));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(ChestBlock.FACING, rotation.rotate(state.getValue(ChestBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ChestBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ChestBlock.FACING, ChestBlock.TYPE, ChestBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ChestBlockEntity chestBlockEntity) {
            chestBlockEntity.recheckOpen();
        }
    }
    
    public void scheduleTickToDirty(final LevelReader level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ChestBlockEntity chestBlockEntity) {
            chestBlockEntity.dirty = true;
        }
    }
    
    public SoundEvent getOpenChestSound() {
        return this.openSound;
    }
    
    public SoundEvent getCloseChestSound() {
        return this.closeSound;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("open_sound").forGetter(ChestBlock::getOpenChestSound), BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("close_sound").forGetter(ChestBlock::getCloseChestSound), BlockBehaviour.propertiesCodec()).apply(instance, (soundEvent, soundEvent1, properties) -> new ChestBlock(() -> BlockEntityType.CHEST, soundEvent, soundEvent1, properties)));
        FACING = HorizontalDirectionalBlock.FACING;
        TYPE = BlockStateProperties.CHEST_TYPE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(14.0, 0.0, 14.0);
        HALF_SHAPES = Shapes.rotateHorizontal(Block.boxZ(14.0, 0.0, 14.0, 0.0, 15.0));
        CHEST_COMBINER = new DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<Container>>() {
            @Override
            public Optional<Container> acceptDouble(final ChestBlockEntity first, final ChestBlockEntity second) {
                return (Optional<Container>)Optional.of(new CompoundContainer(first, second));
            }
            
            @Override
            public Optional<Container> acceptSingle(final ChestBlockEntity single) {
                return (Optional<Container>)Optional.of(single);
            }
            
            @Override
            public Optional<Container> acceptNone() {
                return Optional.empty();
            }
        };
        NULLABLE_CHEST_COMBINER = new DoubleBlockCombiner.Combiner<ChestBlockEntity, Container>() {
            @Override
            public Container acceptDouble(final ChestBlockEntity first, final ChestBlockEntity second) {
                return new CompoundContainer(first, second);
            }
            
            @Override
            public Container acceptSingle(final ChestBlockEntity single) {
                return single;
            }
            
            @Override
            public Container acceptNone() {
                return null;
            }
        };
        ChestBlock.MENU_PROVIDER_COMBINER = new DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>>() {
            @Override
            public Optional<MenuProvider> acceptDouble(final ChestBlockEntity first, final ChestBlockEntity second) {
                final Container container = new CompoundContainer(first, second);
                return (Optional<MenuProvider>)Optional.of(DoubleInventory.wrap(new MenuProvider(this) {
                    @Override
                    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
                        if (first.canOpen(player) && second.canOpen(player)) {
                            first.unpackLootTable(playerInventory.player);
                            second.unpackLootTable(playerInventory.player);
                            return ChestMenu.sixRows(containerId, playerInventory, container);
                        }
                        final Direction connectedDirection = ChestBlock.getConnectedDirection(first.getBlockState());
                        final Vec3 center = first.getBlockPos().getCenter();
                        final Vec3 vec3 = center.add(connectedDirection.getStepX() / 2.0, 0.0, connectedDirection.getStepZ() / 2.0);
                        BaseContainerBlockEntity.sendChestLockedNotifications(vec3, player, this.getDisplayName());
                        return null;
                    }
                    
                    @Override
                    public Component getDisplayName() {
                        if (first.hasCustomName()) {
                            return first.getDisplayName();
                        }
                        return second.hasCustomName() ? second.getDisplayName() : Component.translatable("container.chestDouble");
                    }
                }, (CompoundContainer)container));
            }
            
            @Override
            public Optional<MenuProvider> acceptSingle(final ChestBlockEntity single) {
                return (Optional<MenuProvider>)Optional.of(single);
            }
            
            @Override
            public Optional<MenuProvider> acceptNone() {
                return Optional.empty();
            }
        };
    }
    
    public static class DoubleInventory implements MenuProvider
    {
        private final MenuProvider delegate;
        public final CompoundContainer container;
        
        private DoubleInventory(final MenuProvider delegate, final CompoundContainer container) {
            this.delegate = delegate;
            this.container = container;
        }
        
        public static DoubleInventory wrap(final MenuProvider delegate, final CompoundContainer container) {
            return new DoubleInventory(delegate, container);
        }
        
        @Override
        public AbstractContainerMenu createMenu(final int syncId, final Inventory playerInventory, final Player player) {
            return this.delegate.createMenu(syncId, playerInventory, player);
        }
        
        @Override
        public Component getDisplayName() {
            return this.delegate.getDisplayName();
        }
    }
}
