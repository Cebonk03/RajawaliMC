// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.IdentityHashMap;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import net.minecraft.world.Containers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import java.util.Map;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class DispenserBlock extends BaseEntityBlock
{
    private static final Logger LOGGER;
    public static final MapCodec<DispenserBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty TRIGGERED;
    private static final DefaultDispenseItemBehavior DEFAULT_BEHAVIOR;
    public static final Map<Item, DispenseItemBehavior> DISPENSER_REGISTRY;
    private static final int TRIGGER_DURATION = 4;
    
    public MapCodec<? extends DispenserBlock> codec() {
        return DispenserBlock.CODEC;
    }
    
    public static void registerBehavior(final ItemLike item, final DispenseItemBehavior behavior) {
        DispenserBlock.DISPENSER_REGISTRY.put(item.asItem(), behavior);
    }
    
    public static void registerProjectileBehavior(final ItemLike item) {
        DispenserBlock.DISPENSER_REGISTRY.put(item.asItem(), new ProjectileDispenseBehavior(item.asItem()));
    }
    
    protected DispenserBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DispenserBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)DispenserBlock.TRIGGERED, false));
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final DispenserBlockEntity dispenserBlockEntity) {
                if (player.openMenu(dispenserBlockEntity).isPresent()) {
                    player.awardStat((dispenserBlockEntity instanceof DropperBlockEntity) ? Stats.INSPECT_DROPPER : Stats.INSPECT_DISPENSER);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    public void dispenseFrom(final ServerLevel level, final BlockState state, final BlockPos pos) {
        final DispenserBlockEntity dispenserBlockEntity = level.getBlockEntity(pos, BlockEntityType.DISPENSER).orElse(null);
        if (dispenserBlockEntity == null) {
            DispenserBlock.LOGGER.warn("Ignoring dispensing attempt for Dispenser without matching block entity at {}", pos);
        }
        else {
            final BlockSource blockSource = new BlockSource(level, pos, state, dispenserBlockEntity);
            final int randomSlot = dispenserBlockEntity.getRandomSlot(level.random);
            if (randomSlot < 0) {
                if (CraftEventFactory.handleBlockFailedDispenseEvent(level, pos)) {
                    level.levelEvent(1001, pos, 0);
                    level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(dispenserBlockEntity.getBlockState()));
                }
            }
            else {
                final ItemStack item = dispenserBlockEntity.getItem(randomSlot);
                final DispenseItemBehavior dispenseMethod = this.getDispenseMethod(level, item);
                if (dispenseMethod != DispenseItemBehavior.NOOP) {
                    if (!CraftEventFactory.handleBlockPreDispenseEvent(level, pos, item, randomSlot)) {
                        return;
                    }
                    dispenserBlockEntity.setItem(randomSlot, dispenseMethod.dispense(blockSource, item));
                }
            }
        }
    }
    
    public static DispenseItemBehavior getDispenseBehavior(final BlockSource pointer, final ItemStack stack) {
        return ((DispenserBlock)pointer.state().getBlock()).getDispenseMethod(pointer.level(), stack);
    }
    
    protected DispenseItemBehavior getDispenseMethod(final Level level, final ItemStack item) {
        if (!item.isItemEnabled(level.enabledFeatures())) {
            return DispenserBlock.DEFAULT_BEHAVIOR;
        }
        final DispenseItemBehavior dispenseItemBehavior = DispenserBlock.DISPENSER_REGISTRY.get(item.getItem());
        return (dispenseItemBehavior != null) ? dispenseItemBehavior : getDefaultDispenseMethod(item);
    }
    
    private static DispenseItemBehavior getDefaultDispenseMethod(final ItemStack stack) {
        return stack.has(DataComponents.EQUIPPABLE) ? EquipmentDispenseItemBehavior.INSTANCE : DispenserBlock.DEFAULT_BEHAVIOR;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        final boolean flag = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        final boolean triggeredValue = state.getValue((Property<Boolean>)DispenserBlock.TRIGGERED);
        if (flag && !triggeredValue) {
            level.scheduleTick(pos, this, 4);
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DispenserBlock.TRIGGERED, true), 2);
        }
        else if (!flag && triggeredValue) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DispenserBlock.TRIGGERED, false), 2);
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.dispenseFrom(level, state, pos);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new DispenserBlockEntity(pos, state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DispenserBlock.FACING, context.getNearestLookingDirection().getOpposite());
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    public static Position getDispensePosition(final BlockSource blockSource) {
        return getDispensePosition(blockSource, 0.7, Vec3.ZERO);
    }
    
    public static Position getDispensePosition(final BlockSource blockSource, final double multiplier, final Vec3 offset) {
        final Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
        return blockSource.center().add(multiplier * direction.getStepX() + offset.x(), multiplier * direction.getStepY() + offset.y(), multiplier * direction.getStepZ() + offset.z());
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(DispenserBlock.FACING, rotation.rotate(state.getValue(DispenserBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(DispenserBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DispenserBlock.FACING, DispenserBlock.TRIGGERED);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = BlockBehaviour.simpleCodec(DispenserBlock::new);
        FACING = DirectionalBlock.FACING;
        TRIGGERED = BlockStateProperties.TRIGGERED;
        DEFAULT_BEHAVIOR = new DefaultDispenseItemBehavior();
        DISPENSER_REGISTRY = new IdentityHashMap<Item, DispenseItemBehavior>();
    }
}
