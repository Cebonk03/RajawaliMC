package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.papermc.paper.inventory.PaperInventoryCustomHolderContainer;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.util.CraftLegacy;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.dreeam.leaf.event.player.PlayerInventoryOverflowEvent;

public class CraftInventory implements Inventory {
   protected final Container inventory;

   public CraftInventory(Container inventory) {
      this.inventory = inventory;
   }

   public Container getInventory() {
      return this.inventory;
   }

   @Override
   public int getSize() {
      return this.getInventory().getContainerSize();
   }

   @Override
   public org.bukkit.inventory.ItemStack getItem(int index) {
      ItemStack item = this.getInventory().getItem(index);
      return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
   }

   protected org.bukkit.inventory.ItemStack[] asCraftMirror(List<ItemStack> mcItems) {
      int size = mcItems.size();
      org.bukkit.inventory.ItemStack[] items = new org.bukkit.inventory.ItemStack[size];

      for (int i = 0; i < size; i++) {
         ItemStack mcItem = mcItems.get(i);
         items[i] = mcItem.isEmpty() ? null : CraftItemStack.asCraftMirror(mcItem);
      }

      return items;
   }

   @Override
   public org.bukkit.inventory.ItemStack[] getStorageContents() {
      return this.getContents();
   }

   @Override
   public void setStorageContents(org.bukkit.inventory.ItemStack[] items) throws IllegalArgumentException {
      this.setContents(items);
   }

   @Override
   public org.bukkit.inventory.ItemStack[] getContents() {
      List<ItemStack> mcItems = this.getInventory().getContents();
      return this.asCraftMirror(mcItems);
   }

   @Override
   public void setContents(org.bukkit.inventory.ItemStack[] items) {
      Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());

      for (int i = 0; i < this.getSize(); i++) {
         if (i >= items.length) {
            this.setItem(i, null);
         } else {
            this.setItem(i, items[i]);
         }
      }
   }

   @Override
   public void setItem(int index, org.bukkit.inventory.ItemStack item) {
      this.getInventory().setItem(index, CraftItemStack.asNMSCopy(item));
   }

   @Override
   public boolean contains(Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      material = CraftLegacy.fromLegacy(material);

      for (org.bukkit.inventory.ItemStack item : this.getStorageContents()) {
         if (item != null && item.getType() == material) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean contains(org.bukkit.inventory.ItemStack item) {
      if (item == null) {
         return false;
      }

      for (org.bukkit.inventory.ItemStack i : this.getStorageContents()) {
         if (item.equals(i)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean contains(Material material, int amount) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      material = CraftLegacy.fromLegacy(material);
      if (amount <= 0) {
         return true;
      }

      for (org.bukkit.inventory.ItemStack item : this.getStorageContents()) {
         if (item != null && item.getType() == material && (amount -= item.getAmount()) <= 0) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean contains(org.bukkit.inventory.ItemStack item, int amount) {
      if (item == null) {
         return false;
      }

      if (amount <= 0) {
         return true;
      }

      for (org.bukkit.inventory.ItemStack i : this.getStorageContents()) {
         if (item.equals(i)) {
            if (--amount <= 0) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public boolean containsAtLeast(org.bukkit.inventory.ItemStack item, int amount) {
      if (item == null) {
         return false;
      }

      if (amount <= 0) {
         return true;
      }

      for (org.bukkit.inventory.ItemStack i : this.getStorageContents()) {
         if (item.isSimilar(i) && (amount -= i.getAmount()) <= 0) {
            return true;
         }
      }

      return false;
   }

   @Override
   public HashMap<Integer, org.bukkit.inventory.ItemStack> all(Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      material = CraftLegacy.fromLegacy(material);
      HashMap<Integer, org.bukkit.inventory.ItemStack> slots = new HashMap<>();
      org.bukkit.inventory.ItemStack[] inventory = this.getStorageContents();

      for (int i = 0; i < inventory.length; i++) {
         org.bukkit.inventory.ItemStack item = inventory[i];
         if (item != null && item.getType() == material) {
            slots.put(i, item);
         }
      }

      return slots;
   }

   @Override
   public HashMap<Integer, org.bukkit.inventory.ItemStack> all(org.bukkit.inventory.ItemStack item) {
      HashMap<Integer, org.bukkit.inventory.ItemStack> slots = new HashMap<>();
      if (item != null) {
         org.bukkit.inventory.ItemStack[] inventory = this.getStorageContents();

         for (int i = 0; i < inventory.length; i++) {
            if (item.equals(inventory[i])) {
               slots.put(i, inventory[i]);
            }
         }
      }

      return slots;
   }

   @Override
   public int first(Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      material = CraftLegacy.fromLegacy(material);
      org.bukkit.inventory.ItemStack[] inventory = this.getStorageContents();

      for (int i = 0; i < inventory.length; i++) {
         org.bukkit.inventory.ItemStack item = inventory[i];
         if (item != null && item.getType() == material) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public int first(org.bukkit.inventory.ItemStack item) {
      return this.first(item, true);
   }

   private int first(org.bukkit.inventory.ItemStack item, boolean withAmount) {
      return this.first(item, withAmount, this.getStorageContents());
   }

   private int first(org.bukkit.inventory.ItemStack item, boolean withAmount, org.bukkit.inventory.ItemStack[] inventory) {
      if (item == null) {
         return -1;
      }

      for (int i = 0; i < inventory.length; i++) {
         if (inventory[i] != null && (withAmount ? item.equals(inventory[i]) : item.isSimilar(inventory[i]))) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public int firstEmpty() {
      org.bukkit.inventory.ItemStack[] inventory = this.getStorageContents();

      for (int i = 0; i < inventory.length; i++) {
         if (inventory[i] == null) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean isEmpty() {
      return this.inventory.isEmpty();
   }

   private int firstPartial(org.bukkit.inventory.ItemStack item) {
      org.bukkit.inventory.ItemStack[] inventory = this.getStorageContents();
      org.bukkit.inventory.ItemStack filteredItem = CraftItemStack.asCraftCopy(item);
      if (item == null) {
         return -1;
      }

      for (int i = 0; i < inventory.length; i++) {
         org.bukkit.inventory.ItemStack cItem = inventory[i];
         if (cItem != null && cItem.getAmount() < this.getMaxItemStack(cItem) && cItem.isSimilar(filteredItem)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public HashMap<Integer, org.bukkit.inventory.ItemStack> addItem(org.bukkit.inventory.ItemStack... items) {
      Preconditions.checkArgument(items != null, "items cannot be null");
      HashMap<Integer, org.bukkit.inventory.ItemStack> leftover = new HashMap<>();

      for (int i = 0; i < items.length; i++) {
         org.bukkit.inventory.ItemStack item = items[i];
         Preconditions.checkArgument(item != null, "ItemStack cannot be null");

         while (true) {
            int firstPartial = this.firstPartial(item);
            if (firstPartial == -1) {
               int firstFree = this.firstEmpty();
               if (firstFree == -1) {
                  leftover.put(i, item);
                  break;
               }

               int maxAmount = this.getMaxItemStack(item);
               if (item.getAmount() <= maxAmount) {
                  this.setItem(firstFree, item);
                  break;
               }

               CraftItemStack stack = CraftItemStack.asCraftCopy(item);
               stack.setAmount(maxAmount);
               this.setItem(firstFree, stack);
               item.setAmount(item.getAmount() - maxAmount);
            } else {
               org.bukkit.inventory.ItemStack partialItem = this.getItem(firstPartial);
               int amount = item.getAmount();
               int partialAmount = partialItem.getAmount();
               int maxAmount = this.getMaxItemStack(partialItem);
               if (amount + partialAmount <= maxAmount) {
                  partialItem.setAmount(amount + partialAmount);
                  this.setItem(firstPartial, partialItem);
                  break;
               }

               partialItem.setAmount(maxAmount);
               this.setItem(firstPartial, partialItem);
               item.setAmount(amount + partialAmount - maxAmount);
            }
         }
      }

      if (PlayerInventoryOverflowEvent.getHandlerList().getRegisteredListeners().length > 0
         && !leftover.isEmpty()
         && this.inventory instanceof net.minecraft.world.entity.player.Inventory
         && this.inventory.getOwner() instanceof Player player) {
         new PlayerInventoryOverflowEvent(player, leftover).callEvent();
         return new HashMap<>();
      } else {
         return leftover;
      }
   }

   @Override
   public HashMap<Integer, org.bukkit.inventory.ItemStack> removeItem(org.bukkit.inventory.ItemStack... items) {
      return this.removeItem(false, items);
   }

   @Override
   public HashMap<Integer, org.bukkit.inventory.ItemStack> removeItemAnySlot(org.bukkit.inventory.ItemStack... items) {
      return this.removeItem(true, items);
   }

   private HashMap<Integer, org.bukkit.inventory.ItemStack> removeItem(boolean searchEntire, org.bukkit.inventory.ItemStack... items) {
      Preconditions.checkArgument(items != null, "items cannot be null");
      HashMap<Integer, org.bukkit.inventory.ItemStack> leftover = new HashMap<>();

      for (int i = 0; i < items.length; i++) {
         org.bukkit.inventory.ItemStack item = items[i];
         Preconditions.checkArgument(item != null, "ItemStack cannot be null");
         int toDelete = item.getAmount();

         do {
            org.bukkit.inventory.ItemStack[] toSearch = searchEntire ? this.getContents() : this.getStorageContents();
            int first = this.first(item, false, toSearch);
            if (first == -1) {
               item.setAmount(toDelete);
               leftover.put(i, item);
               break;
            }

            org.bukkit.inventory.ItemStack itemStack = this.getItem(first);
            int amount = itemStack.getAmount();
            if (amount <= toDelete) {
               toDelete -= amount;
               this.clear(first);
            } else {
               itemStack.setAmount(amount - toDelete);
               this.setItem(first, itemStack);
               toDelete = 0;
            }
         } while (toDelete > 0);
      }

      return leftover;
   }

   private int getMaxItemStack(org.bukkit.inventory.ItemStack itemstack) {
      return Math.min(itemstack.getMaxStackSize(), this.getInventory().getMaxStackSize());
   }

   @Override
   public void remove(Material material) {
      Preconditions.checkArgument(material != null, "Material cannot be null");
      material = CraftLegacy.fromLegacy(material);
      org.bukkit.inventory.ItemStack[] items = this.getStorageContents();

      for (int i = 0; i < items.length; i++) {
         if (items[i] != null && items[i].getType() == material) {
            this.clear(i);
         }
      }
   }

   @Override
   public void remove(org.bukkit.inventory.ItemStack item) {
      org.bukkit.inventory.ItemStack[] items = this.getStorageContents();

      for (int i = 0; i < items.length; i++) {
         if (items[i] != null && items[i].equals(item)) {
            this.clear(i);
         }
      }
   }

   @Override
   public void clear(int index) {
      this.setItem(index, null);
   }

   @Override
   public void clear() {
      for (int i = 0; i < this.getSize(); i++) {
         this.clear(i);
      }
   }

   @Override
   public int close() {
      int count = this.inventory.getViewers().size();
      Lists.newArrayList(this.inventory.getViewers()).forEach(HumanEntity::closeInventory);
      return count;
   }

   @Override
   public ListIterator<org.bukkit.inventory.ItemStack> iterator() {
      return new InventoryIterator(this);
   }

   @Override
   public ListIterator<org.bukkit.inventory.ItemStack> iterator(int index) {
      if (index < 0) {
         index += this.getSize() + 1;
      }

      return new InventoryIterator(this, index);
   }

   @Override
   public List<HumanEntity> getViewers() {
      return this.inventory.getViewers();
   }

   @Override
   public InventoryType getType() {
      if (this.inventory instanceof CraftingContainer) {
         if (this.inventory instanceof CrafterBlockEntity) {
            return InventoryType.CRAFTER;
         } else {
            return this.inventory.getContainerSize() >= 9 ? InventoryType.WORKBENCH : InventoryType.CRAFTING;
         }
      } else if (this.inventory instanceof net.minecraft.world.entity.player.Inventory) {
         return InventoryType.PLAYER;
      } else if (this.inventory instanceof DropperBlockEntity) {
         return InventoryType.DROPPER;
      } else if (this.inventory instanceof DispenserBlockEntity) {
         return InventoryType.DISPENSER;
      } else if (this.inventory instanceof BlastFurnaceBlockEntity) {
         return InventoryType.BLAST_FURNACE;
      } else if (this.inventory instanceof SmokerBlockEntity) {
         return InventoryType.SMOKER;
      } else if (this.inventory instanceof AbstractFurnaceBlockEntity) {
         return InventoryType.FURNACE;
      } else if (this instanceof CraftInventoryEnchanting) {
         return InventoryType.ENCHANTING;
      } else if (this.inventory instanceof BrewingStandBlockEntity) {
         return InventoryType.BREWING;
      } else if (this.inventory instanceof CraftInventoryCustom.MinecraftInventory) {
         return ((CraftInventoryCustom.MinecraftInventory)this.inventory).getType();
      } else if (this.inventory instanceof PaperInventoryCustomHolderContainer holderContainer) {
         return holderContainer.getType();
      } else if (this.inventory instanceof PlayerEnderChestContainer) {
         return InventoryType.ENDER_CHEST;
      } else if (this.inventory instanceof MerchantContainer) {
         return InventoryType.MERCHANT;
      } else if (this instanceof CraftInventoryBeacon) {
         return InventoryType.BEACON;
      } else if (this instanceof CraftInventoryAnvil) {
         return InventoryType.ANVIL;
      } else if (this instanceof CraftInventorySmithing) {
         return InventoryType.SMITHING;
      } else if (this.inventory instanceof Hopper) {
         return InventoryType.HOPPER;
      } else if (this.inventory instanceof ShulkerBoxBlockEntity) {
         return InventoryType.SHULKER_BOX;
      } else if (this.inventory instanceof BarrelBlockEntity) {
         return InventoryType.BARREL;
      } else if (this.inventory instanceof LecternBlockEntity.LecternInventory) {
         return InventoryType.LECTERN;
      } else if (this.inventory instanceof ChiseledBookShelfBlockEntity) {
         return InventoryType.CHISELED_BOOKSHELF;
      } else if (this.inventory instanceof ShelfBlockEntity) {
         return InventoryType.SHELF;
      } else if (this instanceof CraftInventoryLoom) {
         return InventoryType.LOOM;
      } else if (this instanceof CraftInventoryCartography) {
         return InventoryType.CARTOGRAPHY;
      } else if (this instanceof CraftInventoryGrindstone) {
         return InventoryType.GRINDSTONE;
      } else if (this instanceof CraftInventoryStonecutter) {
         return InventoryType.STONECUTTER;
      } else if (this.inventory instanceof ComposterBlock.EmptyContainer
         || this.inventory instanceof ComposterBlock.InputContainer
         || this.inventory instanceof ComposterBlock.OutputContainer) {
         return InventoryType.COMPOSTER;
      } else if (this.inventory instanceof JukeboxBlockEntity) {
         return InventoryType.JUKEBOX;
      } else {
         return this.inventory instanceof DecoratedPotBlockEntity ? InventoryType.DECORATED_POT : InventoryType.CHEST;
      }
   }

   @Override
   public InventoryHolder getHolder() {
      return this.inventory.getOwner();
   }

   @Override
   public InventoryHolder getHolder(boolean useSnapshot) {
      return this.inventory instanceof BlockEntity blockEntity ? blockEntity.getOwner(useSnapshot) : this.getHolder();
   }

   @Override
   public int getMaxStackSize() {
      return this.inventory.getMaxStackSize();
   }

   @Override
   public void setMaxStackSize(int size) {
      this.inventory.setMaxStackSize(size);
   }

   @Override
   public int hashCode() {
      return this.inventory.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof CraftInventory && ((CraftInventory)obj).inventory.equals(this.inventory);
   }

   @Override
   public Location getLocation() {
      return this.inventory.getLocation();
   }
}
