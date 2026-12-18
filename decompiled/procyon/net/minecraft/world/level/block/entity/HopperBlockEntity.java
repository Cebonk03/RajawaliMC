// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.phys.AABB;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.block.Block;
import org.bukkit.event.inventory.HopperInventorySearchEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.entity.Item;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.WorldlyContainer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import net.minecraft.world.CompoundContainer;
import org.bukkit.inventory.Inventory;
import io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.Iterator;
import java.util.function.BooleanSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HopperBlock;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ContainerUser;
import java.util.function.BiPredicate;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.Container;
import java.lang.ref.WeakReference;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;

public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper
{
    public static final int MOVE_ITEM_SPEED = 8;
    public static final int HOPPER_CONTAINER_SIZE = 5;
    private static final int[][] CACHED_SLOTS;
    private static final int NO_COOLDOWN_TIME = -1;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
    public int cooldownTime;
    private long tickedGameTime;
    private Direction facing;
    public List<HumanEntity> transaction;
    private int maxStack;
    private final double levelX;
    private final double levelY;
    private final double levelZ;
    private int containerSize;
    private WeakReference<Container> pushContainer;
    private WeakReference<Container> pullContainer;
    private ValueInput lazyItemsDeferredInput;
    private boolean areLazyItemsLoaded;
    private ListTag rawLazyItemsNbt;
    private static final int HOPPER_EMPTY = 0;
    private static final int HOPPER_HAS_ITEMS = 1;
    private static final int HOPPER_IS_FULL = 2;
    public static boolean skipHopperEvents;
    private static boolean skipPullModeEventFire;
    private static boolean skipPushModeEventFire;
    private static final BiPredicate<ItemStack, Integer> STACK_SIZE_TEST;
    private static final BiPredicate<ItemStack, Integer> IS_EMPTY_TEST;
    
    @Override
    public void startOpen(final ContainerUser player) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        super.startOpen(player);
    }
    
    @Override
    public List<ItemStack> getContents() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.items;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    public HopperBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.HOPPER, pos, blockState);
        this.items = new InternalBackedNonNullList(5);
        this.cooldownTime = -1;
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.containerSize = 5;
        this.pushContainer = new WeakReference<Container>(null);
        this.pullContainer = new WeakReference<Container>(null);
        this.lazyItemsDeferredInput = null;
        this.areLazyItemsLoaded = true;
        this.rawLazyItemsNbt = null;
        this.facing = blockState.getValue(HopperBlock.FACING);
        this.levelX = pos.getX() + 0.5;
        this.levelY = pos.getY() + 0.5;
        this.levelZ = pos.getZ() + 0.5;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = new InternalBackedNonNullList(this.getContainerSize());
        this.containerSize = this.items.size();
        if (UniverseConfig.optimizedContainerLoading) {
            this.lazyItemsDeferredInput = input;
            this.areLazyItemsLoaded = false;
            if (input instanceof final TagValueInput tagInput) {
                final CompoundTag tag = tagInput.input;
                if (tag != null) {
                    tag.getList("Items").ifPresent(list -> this.rawLazyItemsNbt = list);
                }
            }
        }
        else if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
        this.cooldownTime = input.getIntOr("TransferCooldown", -1);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        if (UniverseConfig.optimizedContainerLoading) {
            if (!this.areLazyItemsLoaded && this.rawLazyItemsNbt != null) {
                super.saveAdditional(output);
                if (!this.trySaveLootTable(output) && output instanceof TagValueOutput) {
                    final TagValueOutput tagOutput = (TagValueOutput)output;
                    tagOutput.output.put("Items", this.rawLazyItemsNbt);
                }
                output.putInt("TransferCooldown", this.cooldownTime);
                return;
            }
            this.ensureLazyItemsAreLoaded();
        }
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
        output.putInt("TransferCooldown", this.cooldownTime);
    }
    
    @Override
    public int getContainerSize() {
        return this.containerSize;
    }
    
    @Override
    public ItemStack removeItem(final int index, final int count) {
        this.unpackLootTable(null, false);
        return ContainerHelper.removeItem(this.getItems(), index, count);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        this.unpackLootTable(null, false);
        this.getItems().set(index, stack);
        stack.limitSize(this.getMaxStackSize(stack));
    }
    
    @Override
    public void setBlockState(final BlockState blockState) {
        super.setBlockState(blockState);
        this.facing = blockState.getValue(HopperBlock.FACING);
        this.pushContainer = new WeakReference<Container>(null);
        this.pullContainer = new WeakReference<Container>(null);
    }
    
    @Override
    protected Component getDefaultName() {
        return HopperBlockEntity.DEFAULT_NAME;
    }
    
    public static void pushItemsTick(final Level level, final BlockPos pos, final BlockState state, final HopperBlockEntity blockEntity) {
        --blockEntity.cooldownTime;
        blockEntity.tickedGameTime = level.getGameTime();
        if (!blockEntity.isOnCooldown()) {
            blockEntity.setCooldown(0);
            final boolean result = tryMoveItems(level, pos, state, blockEntity, () -> suckInItems(level, blockEntity));
            if (!result && blockEntity.level.spigotConfig.hopperCheck > 1) {
                blockEntity.setCooldown(blockEntity.level.spigotConfig.hopperCheck);
            }
        }
    }
    
    private static int getFullState(final HopperBlockEntity hopper) {
        hopper.unpackLootTable(null, false);
        final List<ItemStack> hopperItems = hopper.getItems();
        final int hopperLen = hopper.containerSize;
        boolean empty = true;
        boolean full = true;
        for (int i = 0; i < hopperLen; ++i) {
            final ItemStack stack = hopperItems.get(i);
            if (stack.isEmpty()) {
                full = false;
            }
            else {
                if (!full) {
                    return 1;
                }
                empty = false;
                if (stack.getCount() != stack.getMaxStackSize()) {
                    return 1;
                }
            }
        }
        return empty ? 0 : (full ? 2 : 1);
    }
    
    private static boolean tryMoveItems(final Level level, final BlockPos pos, final BlockState state, final HopperBlockEntity blockEntity, final BooleanSupplier validator) {
        if (level.isClientSide()) {
            return false;
        }
        if (!blockEntity.isOnCooldown() && state.getValue((Property<Boolean>)HopperBlock.ENABLED)) {
            boolean flag = false;
            final int fullState = getFullState(blockEntity);
            if (fullState != 0) {
                flag = ejectItems(level, pos, blockEntity);
            }
            if (fullState != 2 || flag) {
                flag |= validator.getAsBoolean();
            }
            if (flag) {
                blockEntity.setCooldown(level.spigotConfig.hopperTransfer);
                BlockEntity.setChanged(level, pos, state);
                return true;
            }
        }
        return false;
    }
    
    private boolean inventoryFull() {
        for (final ItemStack itemStack : this.items) {
            if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }
    
    private static boolean hopperPush(final Level level, final Container destination, final Direction direction, final HopperBlockEntity hopper) {
        HopperBlockEntity.skipPushModeEventFire = HopperBlockEntity.skipHopperEvents;
        boolean foundItem = false;
        for (int i = 0, len = hopper.getContainerSize(); i < len; ++i) {
            final ItemStack item = hopper.getItem(i);
            if (!item.isEmpty()) {
                foundItem = true;
                ItemStack movedItem;
                ItemStack origItemStack = movedItem = item;
                final int originalItemCount = origItemStack.getCount();
                final int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
                origItemStack.setCount(movedItemCount);
                if (!HopperBlockEntity.skipPushModeEventFire) {
                    movedItem = callPushMoveEvent(destination, movedItem, hopper);
                    if (movedItem == null) {
                        origItemStack.setCount(originalItemCount);
                        return false;
                    }
                }
                final ItemStack remainingItem = addItem(hopper, destination, movedItem, direction);
                final int remainingItemCount = remainingItem.getCount();
                if (remainingItemCount != movedItemCount) {
                    origItemStack = origItemStack.copy(true);
                    origItemStack.setCount(originalItemCount);
                    if (!origItemStack.isEmpty()) {
                        origItemStack.setCount(originalItemCount - movedItemCount + remainingItemCount);
                    }
                    hopper.setItem(i, origItemStack);
                    destination.setChanged();
                    return true;
                }
                origItemStack.setCount(originalItemCount);
            }
        }
        if (foundItem && level.paperConfig().hopper.cooldownWhenFull) {
            hopper.setCooldown(level.spigotConfig.hopperTransfer);
        }
        return false;
    }
    
    private static boolean hopperPull(final Level level, final Hopper hopper, final Container container, ItemStack origItemStack, final int i) {
        ItemStack movedItem = origItemStack;
        final int originalItemCount = origItemStack.getCount();
        final int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
        container.setChanged();
        movedItem.setCount(movedItemCount);
        if (!HopperBlockEntity.skipPullModeEventFire) {
            movedItem = callPullMoveEvent(hopper, container, movedItem);
            if (movedItem == null) {
                origItemStack.setCount(originalItemCount);
                return true;
            }
        }
        final ItemStack remainingItem = addItem(container, hopper, movedItem, null);
        final int remainingItemCount = remainingItem.getCount();
        if (remainingItemCount != movedItemCount) {
            origItemStack = origItemStack.copy(true);
            origItemStack.setCount(originalItemCount);
            if (!origItemStack.isEmpty()) {
                origItemStack.setCount(originalItemCount - movedItemCount + remainingItemCount);
            }
            BlockEntity.ignoreBlockEntityUpdates = true;
            container.setItem(i, origItemStack);
            BlockEntity.ignoreBlockEntityUpdates = false;
            container.setChanged();
            return true;
        }
        origItemStack.setCount(originalItemCount);
        if (level.paperConfig().hopper.cooldownWhenFull) {
            applyCooldown(hopper);
        }
        return false;
    }
    
    private static ItemStack callPushMoveEvent(final Container destination, final ItemStack itemStack, final HopperBlockEntity hopper) {
        final Inventory destinationInventory = getInventory(destination);
        final PaperInventoryMoveItemEvent event = new PaperInventoryMoveItemEvent(hopper.getOwner(false).getInventory(), CraftItemStack.asCraftMirror(itemStack), destinationInventory, true);
        final boolean result = event.callEvent();
        if (!event.calledGetItem && !event.calledSetItem) {
            HopperBlockEntity.skipPushModeEventFire = true;
        }
        if (!result) {
            applyCooldown(hopper);
            return null;
        }
        if (event.calledSetItem) {
            return CraftItemStack.asNMSCopy(event.getItem());
        }
        return itemStack;
    }
    
    private static ItemStack callPullMoveEvent(final Hopper hopper, final Container container, final ItemStack itemstack) {
        final Inventory sourceInventory = getInventory(container);
        final Inventory destination = getInventory(hopper);
        final PaperInventoryMoveItemEvent event = new PaperInventoryMoveItemEvent(sourceInventory, CraftItemStack.asCraftMirror(itemstack), destination, false);
        final boolean result = event.callEvent();
        if (!event.calledGetItem && !event.calledSetItem) {
            HopperBlockEntity.skipPullModeEventFire = true;
        }
        if (!result) {
            applyCooldown(hopper);
            return null;
        }
        if (event.calledSetItem) {
            return CraftItemStack.asNMSCopy(event.getItem());
        }
        return itemstack;
    }
    
    private static Inventory getInventory(final Container container) {
        Inventory sourceInventory;
        if (container instanceof final CompoundContainer compoundContainer) {
            sourceInventory = new CraftInventoryDoubleChest(compoundContainer);
        }
        else if (container instanceof final BlockEntity blockEntity) {
            sourceInventory = blockEntity.getOwner(false).getInventory();
        }
        else if (container.getOwner() != null) {
            sourceInventory = container.getOwner().getInventory();
        }
        else {
            sourceInventory = new CraftInventory(container);
        }
        return sourceInventory;
    }
    
    private static void applyCooldown(final Hopper hopper) {
        if (hopper instanceof final HopperBlockEntity blockEntity) {
            if (blockEntity.getLevel() != null) {
                blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
            }
        }
    }
    
    private static boolean allMatch(final Container container, final Direction direction, final BiPredicate<ItemStack, Integer> test) {
        if (container instanceof final WorldlyContainer worldlyContainer) {
            for (final int slot : worldlyContainer.getSlotsForFace(direction)) {
                if (!test.test(container.getItem(slot), slot)) {
                    return false;
                }
            }
        }
        else {
            for (int size = container.getContainerSize(), slot2 = 0; slot2 < size; ++slot2) {
                if (!test.test(container.getItem(slot2), slot2)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private static boolean anyMatch(final Container container, final Direction direction, final BiPredicate<ItemStack, Integer> test) {
        if (container instanceof final WorldlyContainer worldlyContainer) {
            for (final int slot : worldlyContainer.getSlotsForFace(direction)) {
                if (test.test(container.getItem(slot), slot)) {
                    return true;
                }
            }
        }
        else {
            for (int size = container.getContainerSize(), slot2 = 0; slot2 < size; ++slot2) {
                if (test.test(container.getItem(slot2), slot2)) {
                    return true;
                }
            }
        }
        return true;
    }
    
    private static boolean ejectItems(final Level level, final BlockPos pos, final HopperBlockEntity blockEntity) {
        final Container cached = blockEntity.pushContainer.get();
        Container attachedContainer = null;
        if (cached != null) {
            attachedContainer = (cached.stillValid() ? cached : null);
        }
        if (attachedContainer == null) {
            attachedContainer = getAttachedContainer(level, pos, blockEntity);
            blockEntity.pushContainer = new WeakReference<Container>(attachedContainer);
        }
        if (attachedContainer == null) {
            return false;
        }
        final Direction opposite = blockEntity.facing.getOpposite();
        if (isFullContainer(attachedContainer, opposite)) {
            if (UniverseConfig.throttleFullTargetContainer > 0) {
                blockEntity.setCooldown(UniverseConfig.throttleFullTargetContainer);
            }
            return false;
        }
        return hopperPush(level, attachedContainer, opposite, blockEntity);
    }
    
    private static int[] getSlots(final Container container, final Direction direction) {
        if (container instanceof final WorldlyContainer worldlyContainer) {
            return worldlyContainer.getSlotsForFace(direction);
        }
        final int containerSize = container.getContainerSize();
        if (containerSize >= HopperBlockEntity.CACHED_SLOTS.length) {
            return createFlatSlots(containerSize);
        }
        final int[] ints = HopperBlockEntity.CACHED_SLOTS[containerSize];
        if (ints != null) {
            return ints;
        }
        final int[] ints2 = createFlatSlots(containerSize);
        return HopperBlockEntity.CACHED_SLOTS[containerSize] = ints2;
    }
    
    private static int[] createFlatSlots(final int size) {
        final int[] ints = new int[size];
        for (int i = 0; i < ints.length; ints[i] = i++) {}
        return ints;
    }
    
    private static boolean isFullContainer(final Container container, final Direction direction) {
        final int[] slots2;
        final int[] slots = slots2 = getSlots(container, direction);
        for (final int i : slots2) {
            final ItemStack item = container.getItem(i);
            if (item.getCount() < item.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean suckInItems(final Level level, final HopperBlockEntity hopper) {
        final BlockPos blockPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
        BlockState blockState = null;
        final Container cached = hopper.pullContainer.get();
        Container sourceContainer = null;
        if (cached != null) {
            sourceContainer = (cached.stillValid() ? cached : null);
        }
        if (sourceContainer == null) {
            sourceContainer = getSourceContainer(level, hopper, blockPos, blockState = level.getBlockState(blockPos));
            hopper.pullContainer = new WeakReference<Container>(sourceContainer);
        }
        return suckInItems(level, hopper, sourceContainer, blockPos, blockState);
    }
    
    public static boolean suckInItems(final Level level, final Hopper hopper) {
        return suckInItems(level, hopper, null);
    }
    
    public static boolean suckInItems(final Level level, final Hopper hopper, Container sourceContainer) {
        final BlockPos blockPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
        final BlockState blockState = level.getBlockState(blockPos);
        if (sourceContainer == null) {
            sourceContainer = getSourceContainer(level, hopper, blockPos, blockState);
        }
        return suckInItems(level, hopper, sourceContainer, blockPos, blockState);
    }
    
    public static boolean suckInItems(final Level level, final Hopper hopper, final Container sourceContainer, final BlockPos blockPos, BlockState blockState) {
        if (sourceContainer != null) {
            final Direction direction = Direction.DOWN;
            HopperBlockEntity.skipPullModeEventFire = HopperBlockEntity.skipHopperEvents;
            for (final int i : getSlots(sourceContainer, direction)) {
                if (tryTakeInItemFromSlot(hopper, sourceContainer, i, direction, level)) {
                    return true;
                }
            }
            return false;
        }
        final boolean flag = hopper.isGridAligned() && ((blockState == null) ? (blockState = level.getBlockState(blockPos)) : blockState).isCollisionShapeFullBlock(level, blockPos) && !blockState.is(BlockTags.DOES_NOT_BLOCK_HOPPERS);
        if (!flag) {
            for (final ItemEntity itemEntity : getItemsAtAndAbove(level, hopper)) {
                if (addItem(hopper, itemEntity)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private static boolean tryTakeInItemFromSlot(final Hopper hopper, final Container container, final int slot, final Direction direction, final Level level) {
        final ItemStack item = container.getItem(slot);
        return !item.isEmpty() && canTakeItemFromContainer(hopper, container, item, slot, direction) && hopperPull(level, hopper, container, item, slot);
    }
    
    public static boolean addItem(final Container container, final ItemEntity item) {
        boolean flag = false;
        if (InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final InventoryPickupItemEvent event = new InventoryPickupItemEvent(getInventory(container), (Item)item.getBukkitEntity());
            if (!event.callEvent()) {
                return false;
            }
        }
        final ItemStack itemStack = item.getItem().copy();
        final ItemStack itemStack2 = addItem(null, container, itemStack, null);
        if (itemStack2.isEmpty()) {
            flag = true;
            item.setItem(ItemStack.EMPTY);
            item.discard(EntityRemoveEvent.Cause.PICKUP);
        }
        else {
            item.setItem(itemStack2);
        }
        return flag;
    }
    
    public static ItemStack addItem(final Container source, final Container destination, ItemStack stack, final Direction direction) {
        if (destination instanceof final WorldlyContainer worldlyContainer) {
            if (direction != null) {
                final int[] slotsForFace = worldlyContainer.getSlotsForFace(direction);
                for (int i = 0; i < slotsForFace.length && !stack.isEmpty(); stack = tryMoveInItem(source, destination, stack, slotsForFace[i], direction), ++i) {}
                return stack;
            }
        }
        for (int containerSize = destination.getContainerSize(), i = 0; i < containerSize && !stack.isEmpty(); stack = tryMoveInItem(source, destination, stack, i, direction), ++i) {}
        return stack;
    }
    
    private static boolean canPlaceItemInContainer(final Container container, final ItemStack stack, final int slot, final Direction direction) {
        if (container.canPlaceItem(slot, stack)) {
            if (container instanceof final WorldlyContainer worldlyContainer) {
                if (!worldlyContainer.canPlaceItemThroughFace(slot, stack, direction)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    private static boolean canTakeItemFromContainer(final Container source, final Container destination, final ItemStack stack, final int slot, final Direction direction) {
        if (destination.canTakeItem(source, slot, stack)) {
            if (destination instanceof final WorldlyContainer worldlyContainer) {
                if (!worldlyContainer.canTakeItemThroughFace(slot, stack, direction)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    private static ItemStack tryMoveInItem(final Container source, final Container destination, ItemStack stack, final int slot, final Direction direction) {
        final ItemStack item = destination.getItem(slot);
        if (canPlaceItemInContainer(destination, stack, slot, direction)) {
            boolean flag = false;
            final boolean isEmpty = destination.isEmpty();
            if (item.isEmpty()) {
                ItemStack leftover = ItemStack.EMPTY;
                if (!stack.isEmpty() && stack.getCount() > (UniverseConfig.respectCustomPotionsMaxStackSizeOnHoppers ? destination.getSlotMaxStackSize(slot) : destination.getMaxStackSize())) {
                    leftover = stack;
                    stack = stack.split(UniverseConfig.respectCustomPotionsMaxStackSizeOnHoppers ? destination.getSlotMaxStackSize(slot) : destination.getMaxStackSize());
                }
                BlockEntity.ignoreBlockEntityUpdates = true;
                destination.setItem(slot, stack);
                BlockEntity.ignoreBlockEntityUpdates = false;
                stack = leftover;
                flag = true;
            }
            else if (canMergeItems(item, stack)) {
                final int i = Math.min(stack.getMaxStackSize(), destination.getMaxStackSize()) - item.getCount();
                final int min = Math.min(stack.getCount(), i);
                stack.shrink(min);
                item.grow(min);
                flag = (min > 0);
            }
            if (flag) {
                if (isEmpty && destination instanceof HopperBlockEntity) {
                    final HopperBlockEntity hopperBlockEntity = (HopperBlockEntity)destination;
                    if (!hopperBlockEntity.isOnCustomCooldown()) {
                        int min = 0;
                        if (source instanceof final HopperBlockEntity hopperBlockEntity2) {
                            if (hopperBlockEntity.tickedGameTime >= hopperBlockEntity2.tickedGameTime) {
                                min = 1;
                            }
                        }
                        hopperBlockEntity.setCooldown(hopperBlockEntity.level.spigotConfig.hopperTransfer - min);
                    }
                }
                destination.setChanged();
            }
        }
        return stack;
    }
    
    private static Container runHopperInventorySearchEvent(final Container container, final CraftBlock hopper, final CraftBlock searchLocation, final HopperInventorySearchEvent.ContainerType containerType) {
        final HopperInventorySearchEvent event = new HopperInventorySearchEvent((container != null) ? new CraftInventory(container) : null, containerType, hopper, searchLocation);
        event.callEvent();
        return (event.getInventory() != null) ? ((CraftInventory)event.getInventory()).getInventory() : null;
    }
    
    private static Container getAttachedContainer(final Level level, final BlockPos pos, final HopperBlockEntity blockEntity) {
        final BlockPos searchPosition = pos.relative(blockEntity.facing);
        final Container inventory = getContainerAt(level, searchPosition);
        if (HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) {
            return inventory;
        }
        final CraftBlock hopper = CraftBlock.at(level, pos);
        final CraftBlock searchBlock = CraftBlock.at(level, searchPosition);
        return runHopperInventorySearchEvent(inventory, hopper, searchBlock, HopperInventorySearchEvent.ContainerType.DESTINATION);
    }
    
    private static Container getSourceContainer(final Level level, final Hopper hopper, final BlockPos pos, final BlockState state) {
        final Container inventory = getContainerAt(level, pos, state, hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
        if (HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) {
            return inventory;
        }
        final BlockPos hopperPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY(), hopper.getLevelZ());
        final CraftBlock hopperBlock = CraftBlock.at(level, hopperPos);
        final CraftBlock containerBlock = CraftBlock.at(level, hopperPos.above());
        return runHopperInventorySearchEvent(inventory, hopperBlock, containerBlock, HopperInventorySearchEvent.ContainerType.SOURCE);
    }
    
    public static List<ItemEntity> getItemsAtAndAbove(final Level level, final Hopper hopper) {
        final AABB aabb = hopper.getSuckAabb().move(hopper.getLevelX() - 0.5, hopper.getLevelY() - 0.5, hopper.getLevelZ() - 0.5);
        return level.getEntitiesOfClass(ItemEntity.class, aabb, (Predicate<? super ItemEntity>)EntitySelector.ENTITY_STILL_ALIVE);
    }
    
    public static Container getContainerAt(final Level level, final BlockPos pos) {
        return getContainerAt(level, pos, level.getBlockState(pos), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, true);
    }
    
    private static Container getContainerAt(final Level level, final BlockPos pos, final BlockState state, final double x, final double y, final double z) {
        return getContainerAt(level, pos, state, x, y, z, false);
    }
    
    private static Container getContainerAt(final Level level, final BlockPos pos, final BlockState state, final double x, final double y, final double z, final boolean optimizeEntities) {
        Container blockContainer = getBlockContainer(level, pos, state);
        if (blockContainer == null && (!optimizeEntities || !level.paperConfig().hopper.ignoreOccludingBlocks || !state.getBukkitMaterial().isOccluding())) {
            blockContainer = getEntityContainer(level, x, y, z);
        }
        return blockContainer;
    }
    
    private static Container getBlockContainer(final Level level, final BlockPos pos, final BlockState state) {
        LevelChunk chunk = null;
        if (!level.spigotConfig.hopperCanLoadChunks) {
            chunk = level.getChunkIfLoaded(pos);
            if (chunk == null) {
                return null;
            }
        }
        final net.minecraft.world.level.block.Block block = state.getBlock();
        if (block instanceof final WorldlyContainerHolder worldlyContainerHolder) {
            return worldlyContainerHolder.getContainer(state, level, pos);
        }
        if (state.hasBlockEntity()) {
            final BlockEntity blockEntity = (chunk == null) ? level.getBlockEntity(pos) : chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
            if (blockEntity instanceof Container container) {
                if (container instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    container = ChestBlock.getContainer((ChestBlock)block, state, level, pos, true);
                }
                return container;
            }
        }
        return null;
    }
    
    private static Container getEntityContainer(final Level level, final double x, final double y, final double z) {
        final List<Entity> entities = level.getEntitiesOfClass((Class<Entity>)Container.class, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5), (Predicate<? super Entity>)EntitySelector.CONTAINER_ENTITY_SELECTOR);
        return entities.isEmpty() ? null : ((Container)entities.get(level.random.nextInt(entities.size())));
    }
    
    private static boolean canMergeItems(final ItemStack stack1, final ItemStack stack2) {
        return stack1.getCount() < stack1.getMaxStackSize() && ItemStack.isSameItemSameComponents(stack1, stack2);
    }
    
    @Override
    public double getLevelX() {
        return this.levelX;
    }
    
    @Override
    public double getLevelY() {
        return this.levelY;
    }
    
    @Override
    public double getLevelZ() {
        return this.levelZ;
    }
    
    @Override
    public boolean isGridAligned() {
        return true;
    }
    
    public void setCooldown(final int cooldownTime) {
        this.cooldownTime = cooldownTime;
    }
    
    private boolean isOnCooldown() {
        return this.cooldownTime > 0;
    }
    
    private boolean isOnCustomCooldown() {
        return this.cooldownTime > 8;
    }
    
    @Override
    protected NonNullList<ItemStack> getItems() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.items;
    }
    
    @Override
    protected void setItems(final NonNullList<ItemStack> items) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        this.items = items;
        this.containerSize = items.size();
    }
    
    public static void entityInside(final Level level, final BlockPos pos, final BlockState state, final Entity entity, final HopperBlockEntity blockEntity) {
        if (entity instanceof final ItemEntity itemEntity) {
            if (!itemEntity.getItem().isEmpty() && entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(blockEntity.getSuckAabb())) {
                tryMoveItems(level, pos, state, blockEntity, () -> addItem(blockEntity, itemEntity));
            }
        }
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final net.minecraft.world.entity.player.Inventory player) {
        return new HopperMenu(id, player, this);
    }
    
    private void ensureLazyItemsAreLoaded() {
        if (!this.areLazyItemsLoaded && this.lazyItemsDeferredInput != null) {
            if (!this.tryLoadLootTable(this.lazyItemsDeferredInput)) {
                ContainerHelper.loadAllItems(this.lazyItemsDeferredInput, this.items);
            }
            this.areLazyItemsLoaded = true;
            this.lazyItemsDeferredInput = null;
        }
    }
    
    static {
        CACHED_SLOTS = new int[54][];
        DEFAULT_NAME = Component.translatable("container.hopper");
        STACK_SIZE_TEST = ((itemStack, i) -> itemStack.getCount() >= itemStack.getMaxStackSize());
        IS_EMPTY_TEST = ((itemStack, i) -> itemStack.isEmpty());
    }
}
