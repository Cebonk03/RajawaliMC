package net.minecraft.world;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryHolder;
import org.jspecify.annotations.Nullable;

public interface Container extends Clearable, SlotProvider, Iterable<ItemStack> {
   float DEFAULT_DISTANCE_BUFFER = 4.0F;
   int MAX_STACK = 99;

   boolean stillValid();

   int getContainerSize();

   boolean isEmpty();

   ItemStack getItem(int var1);

   ItemStack removeItem(int var1, int var2);

   ItemStack removeItemNoUpdate(int var1);

   void setItem(int var1, ItemStack var2);

   int getMaxStackSize();

   default int getMaxStackSize(ItemStack stack) {
      return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
   }

   void setChanged();

   boolean stillValid(Player var1);

   default void startOpen(ContainerUser user) {
   }

   default void stopOpen(ContainerUser user) {
   }

   default List<ContainerUser> getEntitiesWithContainerOpen() {
      return List.of();
   }

   default boolean canPlaceItem(int slot, ItemStack stack) {
      return true;
   }

   default boolean canTakeItem(Container target, int slot, ItemStack stack) {
      return true;
   }

   default int countItem(Item item) {
      int i = 0;

      for (ItemStack itemStack : this) {
         if (itemStack.getItem().equals(item)) {
            i += itemStack.getCount();
         }
      }

      return i;
   }

   default boolean hasAnyOf(Item[] items) {
      int itr = 0;

      for (int len = this.getContainerSize(); itr < len; itr++) {
         ItemStack itemStack = this.getItem(itr);

         for (Item item : items) {
            if (itemStack.is(item)) {
               return true;
            }
         }
      }

      return false;
   }

   default boolean hasAnyOf(Set<Item> set) {
      return this.hasAnyMatching(item -> !item.isEmpty() && set.contains(item.getItem()));
   }

   default boolean hasAnyMatching(Predicate<ItemStack> predicate) {
      for (ItemStack itemStack : this) {
         if (predicate.test(itemStack)) {
            return true;
         }
      }

      return false;
   }

   static boolean stillValidBlockEntity(BlockEntity blockEntity, Player player) {
      return stillValidBlockEntity(blockEntity, player, 4.0F);
   }

   static boolean stillValidBlockEntity(BlockEntity blockEntity, Player player, float distance) {
      Level level = blockEntity.getLevel();
      BlockPos blockPos = blockEntity.getBlockPos();
      return level != null && level.getBlockEntity(blockPos) == blockEntity && player.isWithinBlockInteractionRange(blockPos, distance);
   }

   @Override
   default @Nullable SlotAccess getSlot(final int slotIndex) {
      return slotIndex >= 0 && slotIndex < this.getContainerSize() ? new SlotAccess() {
         @Override
         public ItemStack get() {
            return Container.this.getItem(slotIndex);
         }

         @Override
         public boolean set(ItemStack carried) {
            Container.this.setItem(slotIndex, carried);
            return true;
         }
      } : null;
   }

   @Override
   default Iterator<ItemStack> iterator() {
      return new Container.ContainerIterator(this);
   }

   List<ItemStack> getContents();

   void onOpen(CraftHumanEntity var1);

   void onClose(CraftHumanEntity var1);

   List<HumanEntity> getViewers();

   @javax.annotation.Nullable
   InventoryHolder getOwner();

   void setMaxStackSize(int var1);

   @javax.annotation.Nullable
   Location getLocation();

   default int getSlotMaxStackSize(int slot) {
      return this.getMaxStackSize();
   }

   class ContainerIterator implements Iterator<ItemStack> {
      private final Container container;
      private int index;
      private final int size;

      public ContainerIterator(Container container) {
         this.container = container;
         this.size = container.getContainerSize();
      }

      @Override
      public boolean hasNext() {
         return this.index < this.size;
      }

      public ItemStack next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         } else {
            return this.container.getItem(this.index++);
         }
      }
   }
}
