package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class HopperMenu extends AbstractContainerMenu {
   public static final int CONTAINER_SIZE = 5;
   private final Container hopper;
   @Nullable
   private CraftInventoryView view = null;
   private final Inventory inventory;

   public CraftInventoryView getBukkitView() {
      if (this.view != null) {
         return this.view;
      }

      CraftInventory inventory = new CraftInventory(this.hopper);
      this.view = new CraftInventoryView<>(this.inventory.player.getBukkitEntity(), inventory, this);
      return this.view;
   }

   public HopperMenu(int containerId, Inventory playerInventory) {
      this(containerId, playerInventory, new SimpleContainer(5));
   }

   public HopperMenu(int containerId, Inventory playerInventory, Container container) {
      super(MenuType.HOPPER, containerId);
      this.hopper = container;
      this.inventory = playerInventory;
      checkContainerSize(container, 5);
      container.startOpen(playerInventory.player);

      for (int i = 0; i < 5; i++) {
         this.addSlot(new Slot(container, i, 44 + i * 18, 20));
      }

      this.addStandardInventorySlots(playerInventory, 8, 51);
   }

   @Override
   public boolean stillValid(Player player) {
      return !super.checkReachable ? true : this.hopper.stillValid(player);
   }

   @Override
   public ItemStack quickMoveStack(Player player, int slotIndex) {
      ItemStack itemStack = ItemStack.EMPTY;
      Slot slot = super.slots.get(slotIndex);
      if (slot != null && slot.hasItem()) {
         ItemStack item = slot.getItem();
         itemStack = item.copy();
         if (slotIndex < this.hopper.getContainerSize()) {
            if (!this.moveItemStackTo(item, this.hopper.getContainerSize(), super.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(item, 0, this.hopper.getContainerSize(), false)) {
            return ItemStack.EMPTY;
         }

         if (item.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return itemStack;
   }

   @Override
   public void removed(Player player) {
      super.removed(player);
      this.hopper.stopOpen(player);
   }
}
