package net.minecraft.world.level.block.entity;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import io.papermc.paper.event.inventory.PaperInventoryMoveItemEvent;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.inventory.HopperInventorySearchEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.Nullable;

public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {
   public static final int MOVE_ITEM_SPEED = 8;
   public static final int HOPPER_CONTAINER_SIZE = 5;
   private static final int[][] CACHED_SLOTS = new int[54][];
   private static final int NO_COOLDOWN_TIME = -1;
   private static final Component DEFAULT_NAME = Component.translatable("container.hopper");
   private NonNullList<ItemStack> items = new InternalBackedNonNullList(5);
   public int cooldownTime = -1;
   private long tickedGameTime;
   private Direction facing;
   public List<HumanEntity> transaction = new ArrayList<>();
   private int maxStack = 99;
   private final double levelX;
   private final double levelY;
   private final double levelZ;
   private int containerSize = 5;
   private WeakReference<Container> pushContainer = new WeakReference<>(null);
   private WeakReference<Container> pullContainer = new WeakReference<>(null);
   private ValueInput lazyItemsDeferredInput = null;
   private boolean areLazyItemsLoaded = true;
   private ListTag rawLazyItemsNbt = null;
   private static final int HOPPER_EMPTY = 0;
   private static final int HOPPER_HAS_ITEMS = 1;
   private static final int HOPPER_IS_FULL = 2;
   public static boolean skipHopperEvents;
   private static boolean skipPullModeEventFire;
   private static boolean skipPushModeEventFire;
   private static final BiPredicate<ItemStack, Integer> STACK_SIZE_TEST = (itemStack, i) -> itemStack.getCount() >= itemStack.getMaxStackSize();
   private static final BiPredicate<ItemStack, Integer> IS_EMPTY_TEST = (itemStack, i) -> itemStack.isEmpty();

   @Override
   public void startOpen(ContainerUser player) {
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
   public void onOpen(CraftHumanEntity player) {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      this.transaction.add(player);
   }

   @Override
   public void onClose(CraftHumanEntity player) {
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
   public void setMaxStackSize(int size) {
      this.maxStack = size;
   }

   public HopperBlockEntity(BlockPos pos, BlockState blockState) {
      super(BlockEntityType.HOPPER, pos, blockState);
      this.facing = blockState.getValue(HopperBlock.FACING);
      this.levelX = pos.getX() + 0.5;
      this.levelY = pos.getY() + 0.5;
      this.levelZ = pos.getZ() + 0.5;
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = new InternalBackedNonNullList(this.getContainerSize());
      this.containerSize = this.items.size();
      if (UniverseConfig.optimizedContainerLoading) {
         this.lazyItemsDeferredInput = input;
         this.areLazyItemsLoaded = false;
         if (input instanceof TagValueInput tagInput) {
            CompoundTag tag = tagInput.input;
            if (tag != null) {
               tag.getList("Items").ifPresent(list -> this.rawLazyItemsNbt = list);
            }
         }
      } else if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.items);
      }

      this.cooldownTime = input.getIntOr("TransferCooldown", -1);
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      if (UniverseConfig.optimizedContainerLoading) {
         if (!this.areLazyItemsLoaded && this.rawLazyItemsNbt != null) {
            super.saveAdditional(output);
            if (!this.trySaveLootTable(output) && output instanceof TagValueOutput tagOutput) {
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
   public ItemStack removeItem(int index, int count) {
      this.unpackLootTable(null, false);
      return ContainerHelper.removeItem(this.getItems(), index, count);
   }

   @Override
   public void setItem(int index, ItemStack stack) {
      this.unpackLootTable(null, false);
      this.getItems().set(index, stack);
      stack.limitSize(this.getMaxStackSize(stack));
   }

   @Override
   public void setBlockState(BlockState blockState) {
      super.setBlockState(blockState);
      this.facing = blockState.getValue(HopperBlock.FACING);
      this.pushContainer = new WeakReference<>(null);
      this.pullContainer = new WeakReference<>(null);
   }

   @Override
   protected Component getDefaultName() {
      return DEFAULT_NAME;
   }

   public static void pushItemsTick(Level level, BlockPos pos, BlockState state, HopperBlockEntity blockEntity) {
      blockEntity.cooldownTime--;
      blockEntity.tickedGameTime = level.getGameTime();
      if (!blockEntity.isOnCooldown()) {
         blockEntity.setCooldown(0);
         boolean result = tryMoveItems(level, pos, state, blockEntity, () -> suckInItems(level, blockEntity));
         if (!result && blockEntity.level.spigotConfig.hopperCheck > 1) {
            blockEntity.setCooldown(blockEntity.level.spigotConfig.hopperCheck);
         }
      }
   }

   private static int getFullState(HopperBlockEntity hopper) {
      hopper.unpackLootTable(null, false);
      List<ItemStack> hopperItems = hopper.getItems();
      int hopperLen = hopper.containerSize;
      boolean empty = true;
      boolean full = true;

      for (int i = 0; i < hopperLen; i++) {
         ItemStack stack = hopperItems.get(i);
         if (stack.isEmpty()) {
            full = false;
         } else {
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

   private static boolean tryMoveItems(Level level, BlockPos pos, BlockState state, HopperBlockEntity blockEntity, BooleanSupplier validator) {
      if (level.isClientSide()) {
         return false;
      }

      if (!blockEntity.isOnCooldown() && state.getValue(HopperBlock.ENABLED)) {
         boolean flag = false;
         int fullState = getFullState(blockEntity);
         if (fullState != 0) {
            flag = ejectItems(level, pos, blockEntity);
         }

         if (fullState != 2 || flag) {
            flag |= validator.getAsBoolean();
         }

         if (flag) {
            blockEntity.setCooldown(level.spigotConfig.hopperTransfer);
            setChanged(level, pos, state);
            return true;
         }
      }

      return false;
   }

   private boolean inventoryFull() {
      for (ItemStack itemStack : this.items) {
         if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   private static boolean hopperPush(Level level, Container destination, Direction direction, HopperBlockEntity hopper) {
      skipPushModeEventFire = skipHopperEvents;
      boolean foundItem = false;
      int i = 0;

      for (int len = hopper.getContainerSize(); i < len; i++) {
         ItemStack item = hopper.getItem(i);
         if (!item.isEmpty()) {
            foundItem = true;
            ItemStack origItemStack = item;
            ItemStack movedItem = origItemStack;
            int originalItemCount = origItemStack.getCount();
            int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
            origItemStack.setCount(movedItemCount);
            if (!skipPushModeEventFire) {
               movedItem = callPushMoveEvent(destination, movedItem, hopper);
               if (movedItem == null) {
                  origItemStack.setCount(originalItemCount);
                  return false;
               }
            }

            ItemStack remainingItem = addItem(hopper, destination, movedItem, direction);
            int remainingItemCount = remainingItem.getCount();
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

   private static boolean hopperPull(Level level, Hopper hopper, Container container, ItemStack origItemStack, int i) {
      ItemStack movedItem = origItemStack;
      int originalItemCount = origItemStack.getCount();
      int movedItemCount = Math.min(level.spigotConfig.hopperAmount, originalItemCount);
      container.setChanged();
      movedItem.setCount(movedItemCount);
      if (!skipPullModeEventFire) {
         movedItem = callPullMoveEvent(hopper, container, movedItem);
         if (movedItem == null) {
            origItemStack.setCount(originalItemCount);
            return true;
         }
      }

      ItemStack remainingItem = addItem(container, hopper, movedItem, null);
      int remainingItemCount = remainingItem.getCount();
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
      } else {
         origItemStack.setCount(originalItemCount);
         if (level.paperConfig().hopper.cooldownWhenFull) {
            applyCooldown(hopper);
         }

         return false;
      }
   }

   private static @Nullable ItemStack callPushMoveEvent(Container destination, ItemStack itemStack, HopperBlockEntity hopper) {
      Inventory destinationInventory = getInventory(destination);
      PaperInventoryMoveItemEvent event = new PaperInventoryMoveItemEvent(
         hopper.getOwner(false).getInventory(), CraftItemStack.asCraftMirror(itemStack), destinationInventory, true
      );
      boolean result = event.callEvent();
      if (!event.calledGetItem && !event.calledSetItem) {
         skipPushModeEventFire = true;
      }

      if (!result) {
         applyCooldown(hopper);
         return null;
      } else {
         return event.calledSetItem ? CraftItemStack.asNMSCopy(event.getItem()) : itemStack;
      }
   }

   private static @Nullable ItemStack callPullMoveEvent(Hopper hopper, Container container, ItemStack itemstack) {
      Inventory sourceInventory = getInventory(container);
      Inventory destination = getInventory(hopper);
      PaperInventoryMoveItemEvent event = new PaperInventoryMoveItemEvent(sourceInventory, CraftItemStack.asCraftMirror(itemstack), destination, false);
      boolean result = event.callEvent();
      if (!event.calledGetItem && !event.calledSetItem) {
         skipPullModeEventFire = true;
      }

      if (!result) {
         applyCooldown(hopper);
         return null;
      } else {
         return event.calledSetItem ? CraftItemStack.asNMSCopy(event.getItem()) : itemstack;
      }
   }

   private static Inventory getInventory(Container container) {
      Inventory sourceInventory;
      if (container instanceof CompoundContainer compoundContainer) {
         sourceInventory = new CraftInventoryDoubleChest(compoundContainer);
      } else if (container instanceof BlockEntity blockEntity) {
         sourceInventory = blockEntity.getOwner(false).getInventory();
      } else if (container.getOwner() != null) {
         sourceInventory = container.getOwner().getInventory();
      } else {
         sourceInventory = new CraftInventory(container);
      }

      return sourceInventory;
   }

   private static void applyCooldown(Hopper hopper) {
      if (hopper instanceof HopperBlockEntity blockEntity && blockEntity.getLevel() != null) {
         blockEntity.setCooldown(blockEntity.getLevel().spigotConfig.hopperTransfer);
      }
   }

   private static boolean allMatch(Container container, Direction direction, BiPredicate<ItemStack, Integer> test) {
      if (container instanceof WorldlyContainer) {
         for (int slot : ((WorldlyContainer)container).getSlotsForFace(direction)) {
            if (!test.test(container.getItem(slot), slot)) {
               return false;
            }
         }
      } else {
         int size = container.getContainerSize();

         for (int slot = 0; slot < size; slot++) {
            if (!test.test(container.getItem(slot), slot)) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean anyMatch(Container container, Direction direction, BiPredicate<ItemStack, Integer> test) {
      if (container instanceof WorldlyContainer) {
         for (int slot : ((WorldlyContainer)container).getSlotsForFace(direction)) {
            if (test.test(container.getItem(slot), slot)) {
               return true;
            }
         }
      } else {
         int size = container.getContainerSize();

         for (int slot = 0; slot < size; slot++) {
            if (test.test(container.getItem(slot), slot)) {
               return true;
            }
         }
      }

      return true;
   }

   private static boolean ejectItems(Level level, BlockPos pos, HopperBlockEntity blockEntity) {
      Container cached = blockEntity.pushContainer.get();
      Container attachedContainer = null;
      if (cached != null) {
         attachedContainer = cached.stillValid() ? cached : null;
      }

      if (attachedContainer == null) {
         attachedContainer = getAttachedContainer(level, pos, blockEntity);
         blockEntity.pushContainer = new WeakReference<>(attachedContainer);
      }

      if (attachedContainer == null) {
         return false;
      }

      Direction opposite = blockEntity.facing.getOpposite();
      if (isFullContainer(attachedContainer, opposite)) {
         if (UniverseConfig.throttleFullTargetContainer > 0) {
            blockEntity.setCooldown(UniverseConfig.throttleFullTargetContainer);
         }

         return false;
      } else {
         return hopperPush(level, attachedContainer, opposite, blockEntity);
      }
   }

   private static int[] getSlots(Container container, Direction direction) {
      if (container instanceof WorldlyContainer worldlyContainer) {
         return worldlyContainer.getSlotsForFace(direction);
      } else {
         int containerSize = container.getContainerSize();
         if (containerSize < CACHED_SLOTS.length) {
            int[] ints = CACHED_SLOTS[containerSize];
            if (ints != null) {
               return ints;
            }

            int[] ints1 = createFlatSlots(containerSize);
            CACHED_SLOTS[containerSize] = ints1;
            return ints1;
         } else {
            return createFlatSlots(containerSize);
         }
      }
   }

   private static int[] createFlatSlots(int size) {
      int[] ints = new int[size];
      int i = 0;

      while (i < ints.length) {
         ints[i] = i++;
      }

      return ints;
   }

   private static boolean isFullContainer(Container container, Direction direction) {
      int[] slots = getSlots(container, direction);

      for (int i : slots) {
         ItemStack item = container.getItem(i);
         if (item.getCount() < item.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   public static boolean suckInItems(Level level, HopperBlockEntity hopper) {
      BlockPos blockPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
      BlockState blockState = null;
      Container cached = hopper.pullContainer.get();
      Container sourceContainer = null;
      if (cached != null) {
         sourceContainer = cached.stillValid() ? cached : null;
      }

      if (sourceContainer == null) {
         sourceContainer = getSourceContainer(level, hopper, blockPos, blockState = level.getBlockState(blockPos));
         hopper.pullContainer = new WeakReference<>(sourceContainer);
      }

      return suckInItems(level, hopper, sourceContainer, blockPos, blockState);
   }

   public static boolean suckInItems(Level level, Hopper hopper) {
      return suckInItems(level, hopper, null);
   }

   public static boolean suckInItems(Level level, Hopper hopper, @Nullable Container sourceContainer) {
      BlockPos blockPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
      BlockState blockState = level.getBlockState(blockPos);
      if (sourceContainer == null) {
         sourceContainer = getSourceContainer(level, hopper, blockPos, blockState);
      }

      return suckInItems(level, hopper, sourceContainer, blockPos, blockState);
   }

   public static boolean suckInItems(Level level, Hopper hopper, @Nullable Container sourceContainer, BlockPos blockPos, BlockState blockState) {
      if (sourceContainer != null) {
         Direction direction = Direction.DOWN;
         skipPullModeEventFire = skipHopperEvents;

         for (int i : getSlots(sourceContainer, direction)) {
            if (tryTakeInItemFromSlot(hopper, sourceContainer, i, direction, level)) {
               return true;
            }
         }

         return false;
      } else {
         boolean flag = hopper.isGridAligned()
            && (blockState == null ? (blockState = level.getBlockState(blockPos)) : blockState).isCollisionShapeFullBlock(level, blockPos)
            && !blockState.is(BlockTags.DOES_NOT_BLOCK_HOPPERS);
         if (!flag) {
            for (ItemEntity itemEntity : getItemsAtAndAbove(level, hopper)) {
               if (addItem(hopper, itemEntity)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static boolean tryTakeInItemFromSlot(Hopper hopper, Container container, int slot, Direction direction, Level level) {
      ItemStack item = container.getItem(slot);
      return !item.isEmpty() && canTakeItemFromContainer(hopper, container, item, slot, direction) ? hopperPull(level, hopper, container, item, slot) : false;
   }

   public static boolean addItem(Container container, ItemEntity item) {
      boolean flag = false;
      if (InventoryPickupItemEvent.getHandlerList().getRegisteredListeners().length > 0) {
         InventoryPickupItemEvent event = new InventoryPickupItemEvent(getInventory(container), (Item)item.getBukkitEntity());
         if (!event.callEvent()) {
            return false;
         }
      }

      ItemStack itemStack = item.getItem().copy();
      ItemStack itemStack1 = addItem(null, container, itemStack, null);
      if (itemStack1.isEmpty()) {
         flag = true;
         item.setItem(ItemStack.EMPTY);
         item.discard(EntityRemoveEvent.Cause.PICKUP);
      } else {
         item.setItem(itemStack1);
      }

      return flag;
   }

   public static ItemStack addItem(@Nullable Container source, Container destination, ItemStack stack, @Nullable Direction direction) {
      if (destination instanceof WorldlyContainer worldlyContainer && direction != null) {
         int[] slotsForFace = worldlyContainer.getSlotsForFace(direction);

         for (int i = 0; i < slotsForFace.length && !stack.isEmpty(); i++) {
            stack = tryMoveInItem(source, destination, stack, slotsForFace[i], direction);
         }
      } else {
         int containerSize = destination.getContainerSize();

         for (int i = 0; i < containerSize && !stack.isEmpty(); i++) {
            stack = tryMoveInItem(source, destination, stack, i, direction);
         }
      }

      return stack;
   }

   private static boolean canPlaceItemInContainer(Container container, ItemStack stack, int slot, @Nullable Direction direction) {
      return container.canPlaceItem(slot, stack)
         && !(container instanceof WorldlyContainer worldlyContainer && !worldlyContainer.canPlaceItemThroughFace(slot, stack, direction));
   }

   private static boolean canTakeItemFromContainer(Container source, Container destination, ItemStack stack, int slot, Direction direction) {
      return destination.canTakeItem(source, slot, stack)
         && !(destination instanceof WorldlyContainer worldlyContainer && !worldlyContainer.canTakeItemThroughFace(slot, stack, direction));
   }

   private static ItemStack tryMoveInItem(@Nullable Container source, Container destination, ItemStack stack, int slot, @Nullable Direction direction) {
      ItemStack item = destination.getItem(slot);
      if (canPlaceItemInContainer(destination, stack, slot, direction)) {
         boolean flag = false;
         boolean isEmpty = destination.isEmpty();
         if (item.isEmpty()) {
            ItemStack leftover = ItemStack.EMPTY;
            if (!stack.isEmpty()
               && stack.getCount()
                  > (UniverseConfig.respectCustomPotionsMaxStackSizeOnHoppers ? destination.getSlotMaxStackSize(slot) : destination.getMaxStackSize())) {
               leftover = stack;
               stack = stack.split(
                  UniverseConfig.respectCustomPotionsMaxStackSizeOnHoppers ? destination.getSlotMaxStackSize(slot) : destination.getMaxStackSize()
               );
            }

            BlockEntity.ignoreBlockEntityUpdates = true;
            destination.setItem(slot, stack);
            BlockEntity.ignoreBlockEntityUpdates = false;
            stack = leftover;
            flag = true;
         } else if (canMergeItems(item, stack)) {
            int i = Math.min(stack.getMaxStackSize(), destination.getMaxStackSize()) - item.getCount();
            int min = Math.min(stack.getCount(), i);
            stack.shrink(min);
            item.grow(min);
            flag = min > 0;
         }

         if (flag) {
            if (isEmpty && destination instanceof HopperBlockEntity hopperBlockEntity && !hopperBlockEntity.isOnCustomCooldown()) {
               int min = 0;
               if (source instanceof HopperBlockEntity hopperBlockEntity1 && hopperBlockEntity.tickedGameTime >= hopperBlockEntity1.tickedGameTime) {
                  min = 1;
               }

               hopperBlockEntity.setCooldown(hopperBlockEntity.level.spigotConfig.hopperTransfer - min);
            }

            destination.setChanged();
         }
      }

      return stack;
   }

   private static @Nullable Container runHopperInventorySearchEvent(
      Container container, CraftBlock hopper, CraftBlock searchLocation, HopperInventorySearchEvent.ContainerType containerType
   ) {
      HopperInventorySearchEvent event = new HopperInventorySearchEvent(
         container != null ? new CraftInventory(container) : null, containerType, hopper, searchLocation
      );
      event.callEvent();
      return event.getInventory() != null ? ((CraftInventory)event.getInventory()).getInventory() : null;
   }

   private static @Nullable Container getAttachedContainer(Level level, BlockPos pos, HopperBlockEntity blockEntity) {
      BlockPos searchPosition = pos.relative(blockEntity.facing);
      Container inventory = getContainerAt(level, searchPosition);
      if (HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) {
         return inventory;
      }

      CraftBlock hopper = CraftBlock.at(level, pos);
      CraftBlock searchBlock = CraftBlock.at(level, searchPosition);
      return runHopperInventorySearchEvent(inventory, hopper, searchBlock, HopperInventorySearchEvent.ContainerType.DESTINATION);
   }

   private static @Nullable Container getSourceContainer(Level level, Hopper hopper, BlockPos pos, BlockState state) {
      Container inventory = getContainerAt(level, pos, state, hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
      if (HopperInventorySearchEvent.getHandlerList().getRegisteredListeners().length == 0) {
         return inventory;
      }

      BlockPos hopperPos = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY(), hopper.getLevelZ());
      CraftBlock hopperBlock = CraftBlock.at(level, hopperPos);
      CraftBlock containerBlock = CraftBlock.at(level, hopperPos.above());
      return runHopperInventorySearchEvent(inventory, hopperBlock, containerBlock, HopperInventorySearchEvent.ContainerType.SOURCE);
   }

   public static List<ItemEntity> getItemsAtAndAbove(Level level, Hopper hopper) {
      AABB aabb = hopper.getSuckAabb().move(hopper.getLevelX() - 0.5, hopper.getLevelY() - 0.5, hopper.getLevelZ() - 0.5);
      return level.getEntitiesOfClass(ItemEntity.class, aabb, EntitySelector.ENTITY_STILL_ALIVE);
   }

   public static @Nullable Container getContainerAt(Level level, BlockPos pos) {
      return getContainerAt(level, pos, level.getBlockState(pos), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, true);
   }

   private static @Nullable Container getContainerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z) {
      return getContainerAt(level, pos, state, x, y, z, false);
   }

   private static @Nullable Container getContainerAt(Level level, BlockPos pos, BlockState state, double x, double y, double z, boolean optimizeEntities) {
      Container blockContainer = getBlockContainer(level, pos, state);
      if (blockContainer == null && (!optimizeEntities || !level.paperConfig().hopper.ignoreOccludingBlocks || !state.getBukkitMaterial().isOccluding())) {
         blockContainer = getEntityContainer(level, x, y, z);
      }

      return blockContainer;
   }

   private static @Nullable Container getBlockContainer(Level level, BlockPos pos, BlockState state) {
      LevelChunk chunk = null;
      if (!level.spigotConfig.hopperCanLoadChunks) {
         chunk = level.getChunkIfLoaded(pos);
         if (chunk == null) {
            return null;
         }
      }

      Block block = state.getBlock();
      if (block instanceof WorldlyContainerHolder) {
         return ((WorldlyContainerHolder)block).getContainer(state, level, pos);
      }

      if (state.hasBlockEntity()
         && (chunk == null ? level.getBlockEntity(pos) : chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE)) instanceof Container container) {
         if (container instanceof ChestBlockEntity && block instanceof ChestBlock) {
            container = ChestBlock.getContainer((ChestBlock)block, state, level, pos, true);
         }

         return container;
      } else {
         return null;
      }
   }

   private static @Nullable Container getEntityContainer(Level level, double x, double y, double z) {
      List<Entity> entities = level.getEntitiesOfClass(
         Container.class, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5), EntitySelector.CONTAINER_ENTITY_SELECTOR
      );
      return !entities.isEmpty() ? (Container)entities.get(level.random.nextInt(entities.size())) : null;
   }

   private static boolean canMergeItems(ItemStack stack1, ItemStack stack2) {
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

   public void setCooldown(int cooldownTime) {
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
   protected void setItems(NonNullList<ItemStack> items) {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      this.items = items;
      this.containerSize = items.size();
   }

   public static void entityInside(Level level, BlockPos pos, BlockState state, Entity entity, HopperBlockEntity blockEntity) {
      if (entity instanceof ItemEntity itemEntity
         && !itemEntity.getItem().isEmpty()
         && entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ()).intersects(blockEntity.getSuckAabb())) {
         tryMoveItems(level, pos, state, blockEntity, () -> addItem(blockEntity, itemEntity));
      }
   }

   @Override
   protected AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory player) {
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
}
