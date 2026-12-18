// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import org.bukkit.inventory.Inventory;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.Container;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import java.util.Iterator;
import org.bukkit.event.block.CrafterCraftEvent;
import java.util.Optional;
import net.minecraft.world.item.crafting.CraftingInput;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class CrafterBlock extends BaseEntityBlock
{
    public static final MapCodec<CrafterBlock> CODEC;
    public static final BooleanProperty CRAFTING;
    public static final BooleanProperty TRIGGERED;
    private static final EnumProperty<FrontAndTop> ORIENTATION;
    private static final int MAX_CRAFTING_TICKS = 6;
    private static final int CRAFTING_TICK_DELAY = 4;
    private static final RecipeCache RECIPE_CACHE;
    private static final int CRAFTER_ADVANCEMENT_DIAMETER = 17;
    
    public CrafterBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(CrafterBlock.ORIENTATION, FrontAndTop.NORTH_UP)).setValue((Property<Comparable>)CrafterBlock.TRIGGERED, false)).setValue((Property<Comparable>)CrafterBlock.CRAFTING, false));
    }
    
    @Override
    protected MapCodec<CrafterBlock> codec() {
        return CrafterBlock.CODEC;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        int redstoneSignal;
        if (blockEntity instanceof final CrafterBlockEntity crafterBlockEntity) {
            redstoneSignal = crafterBlockEntity.getRedstoneSignal();
        }
        else {
            redstoneSignal = 0;
        }
        return redstoneSignal;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
        final boolean triggeredValue = state.getValue((Property<Boolean>)CrafterBlock.TRIGGERED);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (hasNeighborSignal && !triggeredValue) {
            level.scheduleTick(pos, this, 4);
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrafterBlock.TRIGGERED, true), 2);
            this.setBlockEntityTriggered(blockEntity, true);
        }
        else if (!hasNeighborSignal && triggeredValue) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrafterBlock.TRIGGERED, false)).setValue((Property<Comparable>)CrafterBlock.CRAFTING, false), 2);
            this.setBlockEntityTriggered(blockEntity, false);
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.dispenseFrom(state, level, pos);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.CRAFTER, CrafterBlockEntity::serverTick);
    }
    
    private void setBlockEntityTriggered(final BlockEntity blockEntity, final boolean triggered) {
        if (blockEntity instanceof final CrafterBlockEntity crafterBlockEntity) {
            crafterBlockEntity.setTriggered(triggered);
        }
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        final CrafterBlockEntity crafterBlockEntity = new CrafterBlockEntity(pos, state);
        crafterBlockEntity.setTriggered(state.hasProperty(CrafterBlock.TRIGGERED) && state.getValue((Property<Boolean>)CrafterBlock.TRIGGERED));
        return crafterBlockEntity;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction opposite = context.getNearestLookingDirection().getOpposite();
        final Direction direction = switch (opposite) {
            default -> throw new MatchException(null, null);
            case DOWN -> context.getHorizontalDirection().getOpposite();
            case UP -> context.getHorizontalDirection();
            case NORTH,  SOUTH,  WEST,  EAST -> Direction.UP;
        };
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CrafterBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(opposite, direction))).setValue((Property<Comparable>)CrafterBlock.TRIGGERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        if (state.getValue((Property<Boolean>)CrafterBlock.TRIGGERED)) {
            level.scheduleTick(pos, this, 4);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final CrafterBlockEntity crafterBlockEntity) {
                player.openMenu(crafterBlockEntity);
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    protected void dispenseFrom(final BlockState state, final ServerLevel level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CrafterBlockEntity crafterBlockEntity) {
            final CraftingInput var11 = crafterBlockEntity.asCraftInput();
            final Optional<RecipeHolder<CraftingRecipe>> potentialResults = getPotentialResults(level, var11);
            if (potentialResults.isEmpty()) {
                level.levelEvent(1050, pos, 0);
            }
            else {
                final RecipeHolder<CraftingRecipe> recipeHolder = potentialResults.get();
                ItemStack itemStack = recipeHolder.value().assemble(var11, level.registryAccess());
                final CrafterCraftEvent event = CraftEventFactory.callCrafterCraftEvent(pos, level, itemStack, recipeHolder);
                if (event.isCancelled()) {
                    return;
                }
                itemStack = CraftItemStack.asNMSCopy(event.getResult());
                if (itemStack.isEmpty()) {
                    level.levelEvent(1050, pos, 0);
                }
                else {
                    crafterBlockEntity.setCraftingTicksRemaining(6);
                    level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrafterBlock.CRAFTING, true), 2);
                    itemStack.onCraftedBySystem(level);
                    this.dispenseItem(level, pos, crafterBlockEntity, itemStack, state, recipeHolder);
                    for (final ItemStack itemStack2 : recipeHolder.value().getRemainingItems(var11)) {
                        if (!itemStack2.isEmpty()) {
                            this.dispenseItem(level, pos, crafterBlockEntity, itemStack2, state, recipeHolder);
                        }
                    }
                    crafterBlockEntity.getItems().forEach(stack -> {
                        if (!stack.isEmpty()) {
                            stack.shrink(1);
                        }
                        return;
                    });
                    crafterBlockEntity.setChanged();
                }
            }
        }
    }
    
    public static Optional<RecipeHolder<CraftingRecipe>> getPotentialResults(final ServerLevel level, final CraftingInput craftingInput) {
        return CrafterBlock.RECIPE_CACHE.get(level, craftingInput);
    }
    
    private void dispenseItem(final ServerLevel level, final BlockPos pos, final CrafterBlockEntity crafter, final ItemStack stack, final BlockState state, final RecipeHolder<?> recipe) {
        final Direction direction = state.getValue(CrafterBlock.ORIENTATION).front();
        final Container containerAt = HopperBlockEntity.getContainerAt(level, pos.relative(direction));
        ItemStack itemStack = stack.copy();
        if (containerAt != null && (containerAt instanceof CrafterBlockEntity || stack.getCount() > containerAt.getMaxStackSize(stack))) {
            final CraftItemStack oitemstack = CraftItemStack.asCraftMirror(itemStack);
            Inventory destinationInventory;
            if (containerAt instanceof final CompoundContainer compoundContainer) {
                destinationInventory = new CraftInventoryDoubleChest(compoundContainer);
            }
            else {
                destinationInventory = containerAt.getOwner().getInventory();
            }
            final InventoryMoveItemEvent event = new InventoryMoveItemEvent(crafter.getOwner().getInventory(), oitemstack, destinationInventory, true);
            level.getCraftServer().getPluginManager().callEvent(event);
            itemStack = CraftItemStack.asNMSCopy(event.getItem());
            while (!itemStack.isEmpty()) {
                if (event.isCancelled()) {
                    break;
                }
                final ItemStack itemStack2 = itemStack.copyWithCount(1);
                final ItemStack itemStack3 = HopperBlockEntity.addItem(crafter, containerAt, itemStack2, direction.getOpposite());
                if (!itemStack3.isEmpty()) {
                    break;
                }
                itemStack.shrink(1);
            }
        }
        else if (containerAt != null) {
            final CraftItemStack oitemstack = CraftItemStack.asCraftMirror(itemStack);
            Inventory destinationInventory;
            if (containerAt instanceof final CompoundContainer compoundContainer) {
                destinationInventory = new CraftInventoryDoubleChest(compoundContainer);
            }
            else {
                destinationInventory = containerAt.getOwner().getInventory();
            }
            final InventoryMoveItemEvent event = new InventoryMoveItemEvent(crafter.getOwner().getInventory(), oitemstack, destinationInventory, true);
            level.getCraftServer().getPluginManager().callEvent(event);
            itemStack = CraftItemStack.asNMSCopy(event.getItem());
            while (!itemStack.isEmpty()) {
                if (event.isCancelled()) {
                    break;
                }
                final int count = itemStack.getCount();
                itemStack = HopperBlockEntity.addItem(crafter, containerAt, itemStack, direction.getOpposite());
                if (count == itemStack.getCount()) {
                    break;
                }
            }
        }
        if (!itemStack.isEmpty()) {
            final Vec3 vec3 = Vec3.atCenterOf(pos);
            final Vec3 vec4 = vec3.relative(direction, 0.7);
            DefaultDispenseItemBehavior.spawnItem(level, itemStack, 6, direction, vec4);
            for (final ServerPlayer serverPlayer : level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(vec3, 17.0, 17.0, 17.0))) {
                CriteriaTriggers.CRAFTER_RECIPE_CRAFTED.trigger(serverPlayer, recipe.id(), crafter.getItems());
            }
            level.levelEvent(1049, pos, 0);
            level.levelEvent(2010, pos, direction.get3DDataValue());
        }
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(CrafterBlock.ORIENTATION, rotation.rotation().rotate(state.getValue(CrafterBlock.ORIENTATION)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return ((StateHolder<O, BlockState>)state).setValue(CrafterBlock.ORIENTATION, mirror.rotation().rotate(state.getValue(CrafterBlock.ORIENTATION)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CrafterBlock.ORIENTATION, CrafterBlock.TRIGGERED, CrafterBlock.CRAFTING);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CrafterBlock::new);
        CRAFTING = BlockStateProperties.CRAFTING;
        TRIGGERED = BlockStateProperties.TRIGGERED;
        ORIENTATION = BlockStateProperties.ORIENTATION;
        RECIPE_CACHE = new RecipeCache(10);
    }
}
