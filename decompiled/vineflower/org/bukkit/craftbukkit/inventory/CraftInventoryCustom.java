package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import io.papermc.paper.inventory.PaperInventoryCustomHolderContainer;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;

public class CraftInventoryCustom extends CraftInventory {
   public CraftInventoryCustom(InventoryHolder owner, InventoryType type, Container delegate) {
      super(new PaperInventoryCustomHolderContainer(owner, delegate, type));
   }

   public CraftInventoryCustom(InventoryHolder owner, InventoryType type) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, type));
   }

   public CraftInventoryCustom(InventoryHolder owner, InventoryType type, Component title) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, type, title));
   }

   public CraftInventoryCustom(InventoryHolder owner, InventoryType type, String title) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, type, title));
   }

   public CraftInventoryCustom(InventoryHolder owner, int size) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, size));
   }

   public CraftInventoryCustom(InventoryHolder owner, int size, Component title) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, size, title));
   }

   public CraftInventoryCustom(InventoryHolder owner, int size, String title) {
      super(new CraftInventoryCustom.MinecraftInventory(owner, size, title));
   }

   public String getTitle() {
      if (super.inventory instanceof CraftInventoryCustom.MinecraftInventory minecraftInventory) {
         return minecraftInventory.getTitle();
      } else if (super.inventory instanceof PaperInventoryCustomHolderContainer customHolderContainer) {
         return customHolderContainer.getTitle();
      } else {
         throw new UnsupportedOperationException(super.inventory.getClass() + " isn't a recognized Container type here");
      }
   }

   public Component title() {
      if (super.inventory instanceof CraftInventoryCustom.MinecraftInventory minecraftInventory) {
         return minecraftInventory.title();
      } else if (super.inventory instanceof PaperInventoryCustomHolderContainer customHolderContainer) {
         return customHolderContainer.title();
      } else {
         throw new UnsupportedOperationException(super.inventory.getClass() + " isn't a recognized Container type here");
      }
   }

   static class MinecraftInventory implements Container {
      private final NonNullList<ItemStack> items;
      private int maxStack = 99;
      private final List<HumanEntity> viewers;
      private final String title;
      private final Component adventure$title;
      private InventoryType type;
      private final InventoryHolder owner;

      public MinecraftInventory(InventoryHolder owner, InventoryType type, Component title) {
         this(owner, type.getDefaultSize(), title);
         this.type = type;
      }

      public MinecraftInventory(InventoryHolder owner, InventoryType type) {
         this(owner, type.getDefaultSize(), type.getDefaultTitle());
         this.type = type;
      }

      public MinecraftInventory(InventoryHolder owner, InventoryType type, String title) {
         this(owner, type.getDefaultSize(), title);
         this.type = type;
      }

      public MinecraftInventory(InventoryHolder owner, int size) {
         this(owner, size, "Chest");
      }

      public MinecraftInventory(InventoryHolder owner, int size, String title) {
         Preconditions.checkArgument(title != null, "title cannot be null");
         this.items = new InternalBackedNonNullList(size);
         this.title = title;
         this.adventure$title = LegacyComponentSerializer.legacySection().deserialize(title);
         this.viewers = new ArrayList<>();
         this.owner = owner;
         this.type = InventoryType.CHEST;
      }

      public MinecraftInventory(InventoryHolder owner, int size, Component title) {
         Preconditions.checkArgument(title != null, "Title cannot be null");
         this.items = new InternalBackedNonNullList(size);
         this.title = LegacyComponentSerializer.legacySection().serialize(title);
         this.adventure$title = title;
         this.viewers = new ArrayList<>();
         this.owner = owner;
         this.type = InventoryType.CHEST;
      }

      @Override
      public boolean stillValid() {
         return true;
      }

      @Override
      public int getContainerSize() {
         return this.items.size();
      }

      @Override
      public ItemStack getItem(int slot) {
         return this.items.get(slot);
      }

      @Override
      public ItemStack removeItem(int slot, int amount) {
         ItemStack stack = this.getItem(slot);
         if (stack == ItemStack.EMPTY) {
            return stack;
         }

         ItemStack result;
         if (stack.getCount() <= amount) {
            this.setItem(slot, ItemStack.EMPTY);
            result = stack;
         } else {
            result = CraftItemStack.copyNMSStack(stack, amount);
            stack.shrink(amount);
         }

         this.setChanged();
         return result;
      }

      @Override
      public ItemStack removeItemNoUpdate(int slot) {
         ItemStack stack = this.getItem(slot);
         if (stack == ItemStack.EMPTY) {
            return stack;
         }

         ItemStack result;
         if (stack.getCount() <= 1) {
            this.setItem(slot, null);
            result = stack;
         } else {
            result = CraftItemStack.copyNMSStack(stack, 1);
            stack.shrink(1);
         }

         return result;
      }

      @Override
      public void setItem(int slot, ItemStack stack) {
         this.items.set(slot, stack);
         if (stack != ItemStack.EMPTY && this.getMaxStackSize() > 0 && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
         }
      }

      @Override
      public int getMaxStackSize() {
         return this.maxStack;
      }

      @Override
      public void setMaxStackSize(int size) {
         this.maxStack = size;
      }

      @Override
      public void setChanged() {
      }

      @Override
      public boolean stillValid(Player player) {
         return true;
      }

      @Override
      public List<ItemStack> getContents() {
         return this.items;
      }

      @Override
      public void onOpen(CraftHumanEntity player) {
         this.viewers.add(player);
      }

      @Override
      public void onClose(CraftHumanEntity player) {
         this.viewers.remove(player);
      }

      @Override
      public List<HumanEntity> getViewers() {
         return this.viewers;
      }

      public InventoryType getType() {
         return this.type;
      }

      @Override
      public InventoryHolder getOwner() {
         return this.owner;
      }

      @Override
      public boolean canPlaceItem(int slot, ItemStack stack) {
         return true;
      }

      @Override
      public void startOpen(ContainerUser player) {
      }

      @Override
      public void stopOpen(ContainerUser player) {
      }

      @Override
      public void clearContent() {
         this.items.clear();
      }

      @Override
      public Location getLocation() {
         return null;
      }

      public Component title() {
         return this.adventure$title;
      }

      public String getTitle() {
         return this.title;
      }

      @Override
      public boolean isEmpty() {
         for (ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
               return false;
            }
         }

         return true;
      }
   }
}
