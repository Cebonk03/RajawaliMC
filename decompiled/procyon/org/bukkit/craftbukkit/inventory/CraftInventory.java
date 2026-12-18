// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.Iterator;
import org.bukkit.Location;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import io.papermc.paper.inventory.PaperInventoryCustomHolderContainer;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.inventory.CraftingContainer;
import org.bukkit.event.inventory.InventoryType;
import java.util.ListIterator;
import org.bukkit.entity.HumanEntity;
import com.google.common.collect.Lists;
import org.bukkit.inventory.InventoryHolder;
import java.util.Map;
import org.bukkit.entity.Player;
import org.dreeam.leaf.event.player.PlayerInventoryOverflowEvent;
import java.util.HashMap;
import org.bukkit.craftbukkit.util.CraftLegacy;
import org.bukkit.Material;
import com.google.common.base.Preconditions;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;

public class CraftInventory implements Inventory
{
    protected final Container inventory;
    
    public CraftInventory(final Container inventory) {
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
    public ItemStack getItem(final int index) {
        final net.minecraft.world.item.ItemStack item = this.getInventory().getItem(index);
        return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
    }
    
    protected ItemStack[] asCraftMirror(final List<net.minecraft.world.item.ItemStack> mcItems) {
        final int size = mcItems.size();
        final ItemStack[] items = new ItemStack[size];
        for (int i = 0; i < size; ++i) {
            final net.minecraft.world.item.ItemStack mcItem = mcItems.get(i);
            items[i] = (mcItem.isEmpty() ? null : CraftItemStack.asCraftMirror(mcItem));
        }
        return items;
    }
    
    @Override
    public ItemStack[] getStorageContents() {
        return this.getContents();
    }
    
    @Override
    public void setStorageContents(final ItemStack[] items) throws IllegalArgumentException {
        this.setContents(items);
    }
    
    @Override
    public ItemStack[] getContents() {
        final List<net.minecraft.world.item.ItemStack> mcItems = this.getInventory().getContents();
        return this.asCraftMirror(mcItems);
    }
    
    @Override
    public void setContents(final ItemStack[] items) {
        Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());
        for (int i = 0; i < this.getSize(); ++i) {
            if (i >= items.length) {
                this.setItem(i, null);
            }
            else {
                this.setItem(i, items[i]);
            }
        }
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        this.getInventory().setItem(index, CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public boolean contains(Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        material = CraftLegacy.fromLegacy(material);
        for (final ItemStack item : this.getStorageContents()) {
            if (item != null && item.getType() == material) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final ItemStack item) {
        if (item == null) {
            return false;
        }
        for (final ItemStack i : this.getStorageContents()) {
            if (item.equals(i)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(Material material, int amount) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        material = CraftLegacy.fromLegacy(material);
        if (amount <= 0) {
            return true;
        }
        for (final ItemStack item : this.getStorageContents()) {
            if (item != null && item.getType() == material && (amount -= item.getAmount()) <= 0) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final ItemStack item, int amount) {
        if (item == null) {
            return false;
        }
        if (amount <= 0) {
            return true;
        }
        for (final ItemStack i : this.getStorageContents()) {
            if (item.equals(i) && --amount <= 0) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsAtLeast(final ItemStack item, int amount) {
        if (item == null) {
            return false;
        }
        if (amount <= 0) {
            return true;
        }
        for (final ItemStack i : this.getStorageContents()) {
            if (item.isSimilar(i) && (amount -= i.getAmount()) <= 0) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public HashMap<Integer, ItemStack> all(Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        material = CraftLegacy.fromLegacy(material);
        final HashMap<Integer, ItemStack> slots = new HashMap<Integer, ItemStack>();
        final ItemStack[] inventory = this.getStorageContents();
        for (int i = 0; i < inventory.length; ++i) {
            final ItemStack item = inventory[i];
            if (item != null && item.getType() == material) {
                slots.put(i, item);
            }
        }
        return slots;
    }
    
    @Override
    public HashMap<Integer, ItemStack> all(final ItemStack item) {
        final HashMap<Integer, ItemStack> slots = new HashMap<Integer, ItemStack>();
        if (item != null) {
            final ItemStack[] inventory = this.getStorageContents();
            for (int i = 0; i < inventory.length; ++i) {
                if (item.equals(inventory[i])) {
                    slots.put(i, inventory[i]);
                }
            }
        }
        return slots;
    }
    
    @Override
    public int first(Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        material = CraftLegacy.fromLegacy(material);
        final ItemStack[] inventory = this.getStorageContents();
        for (int i = 0; i < inventory.length; ++i) {
            final ItemStack item = inventory[i];
            if (item != null && item.getType() == material) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int first(final ItemStack item) {
        return this.first(item, true);
    }
    
    private int first(final ItemStack item, final boolean withAmount) {
        return this.first(item, withAmount, this.getStorageContents());
    }
    
    private int first(final ItemStack item, final boolean withAmount, final ItemStack[] inventory) {
        if (item == null) {
            return -1;
        }
        for (int i = 0; i < inventory.length; ++i) {
            if (inventory[i] != null) {
                if (withAmount) {
                    if (!item.equals(inventory[i])) {
                        continue;
                    }
                }
                else if (!item.isSimilar(inventory[i])) {
                    continue;
                }
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public int firstEmpty() {
        final ItemStack[] inventory = this.getStorageContents();
        for (int i = 0; i < inventory.length; ++i) {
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
    
    private int firstPartial(final ItemStack item) {
        final ItemStack[] inventory = this.getStorageContents();
        final ItemStack filteredItem = CraftItemStack.asCraftCopy(item);
        if (item == null) {
            return -1;
        }
        for (int i = 0; i < inventory.length; ++i) {
            final ItemStack cItem = inventory[i];
            if (cItem != null && cItem.getAmount() < this.getMaxItemStack(cItem) && cItem.isSimilar(filteredItem)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public HashMap<Integer, ItemStack> addItem(final ItemStack... items) {
        Preconditions.checkArgument(items != null, (Object)"items cannot be null");
        final HashMap<Integer, ItemStack> leftover = new HashMap<Integer, ItemStack>();
        for (int i = 0; i < items.length; ++i) {
            final ItemStack item = items[i];
            Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
            while (true) {
                final int firstPartial = this.firstPartial(item);
                if (firstPartial == -1) {
                    final int firstFree = this.firstEmpty();
                    if (firstFree == -1) {
                        leftover.put(i, item);
                        break;
                    }
                    final int maxAmount = this.getMaxItemStack(item);
                    if (item.getAmount() <= maxAmount) {
                        this.setItem(firstFree, item);
                        break;
                    }
                    final CraftItemStack stack = CraftItemStack.asCraftCopy(item);
                    stack.setAmount(maxAmount);
                    this.setItem(firstFree, stack);
                    item.setAmount(item.getAmount() - maxAmount);
                }
                else {
                    final ItemStack partialItem = this.getItem(firstPartial);
                    final int amount = item.getAmount();
                    final int partialAmount = partialItem.getAmount();
                    final int maxAmount2 = this.getMaxItemStack(partialItem);
                    if (amount + partialAmount <= maxAmount2) {
                        partialItem.setAmount(amount + partialAmount);
                        this.setItem(firstPartial, partialItem);
                        break;
                    }
                    partialItem.setAmount(maxAmount2);
                    this.setItem(firstPartial, partialItem);
                    item.setAmount(amount + partialAmount - maxAmount2);
                }
            }
        }
        if (PlayerInventoryOverflowEvent.getHandlerList().getRegisteredListeners().length > 0 && !leftover.isEmpty() && this.inventory instanceof net.minecraft.world.entity.player.Inventory) {
            final InventoryHolder owner = this.inventory.getOwner();
            if (owner instanceof final Player player) {
                new PlayerInventoryOverflowEvent(player, leftover).callEvent();
                return new HashMap<Integer, ItemStack>();
            }
        }
        return leftover;
    }
    
    @Override
    public HashMap<Integer, ItemStack> removeItem(final ItemStack... items) {
        return this.removeItem(false, items);
    }
    
    @Override
    public HashMap<Integer, ItemStack> removeItemAnySlot(final ItemStack... items) {
        return this.removeItem(true, items);
    }
    
    private HashMap<Integer, ItemStack> removeItem(final boolean searchEntire, final ItemStack... items) {
        Preconditions.checkArgument(items != null, (Object)"items cannot be null");
        final HashMap<Integer, ItemStack> leftover = new HashMap<Integer, ItemStack>();
        for (int i = 0; i < items.length; ++i) {
            final ItemStack item = items[i];
            Preconditions.checkArgument(item != null, (Object)"ItemStack cannot be null");
            int toDelete = item.getAmount();
            do {
                final ItemStack[] toSearch = searchEntire ? this.getContents() : this.getStorageContents();
                final int first = this.first(item, false, toSearch);
                if (first == -1) {
                    item.setAmount(toDelete);
                    leftover.put(i, item);
                    break;
                }
                final ItemStack itemStack = this.getItem(first);
                final int amount = itemStack.getAmount();
                if (amount <= toDelete) {
                    toDelete -= amount;
                    this.clear(first);
                }
                else {
                    itemStack.setAmount(amount - toDelete);
                    this.setItem(first, itemStack);
                    toDelete = 0;
                }
            } while (toDelete > 0);
        }
        return leftover;
    }
    
    private int getMaxItemStack(final ItemStack itemstack) {
        return Math.min(itemstack.getMaxStackSize(), this.getInventory().getMaxStackSize());
    }
    
    @Override
    public void remove(Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        material = CraftLegacy.fromLegacy(material);
        final ItemStack[] items = this.getStorageContents();
        for (int i = 0; i < items.length; ++i) {
            if (items[i] != null && items[i].getType() == material) {
                this.clear(i);
            }
        }
    }
    
    @Override
    public void remove(final ItemStack item) {
        final ItemStack[] items = this.getStorageContents();
        for (int i = 0; i < items.length; ++i) {
            if (items[i] != null && items[i].equals(item)) {
                this.clear(i);
            }
        }
    }
    
    @Override
    public void clear(final int index) {
        this.setItem(index, null);
    }
    
    @Override
    public void clear() {
        for (int i = 0; i < this.getSize(); ++i) {
            this.clear(i);
        }
    }
    
    @Override
    public int close() {
        final int count = this.inventory.getViewers().size();
        Lists.newArrayList((Iterable<?>)this.inventory.getViewers()).forEach(HumanEntity::closeInventory);
        return count;
    }
    
    @Override
    public ListIterator<ItemStack> iterator() {
        return new InventoryIterator(this);
    }
    
    @Override
    public ListIterator<ItemStack> iterator(int index) {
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
            }
            return (this.inventory.getContainerSize() >= 9) ? InventoryType.WORKBENCH : InventoryType.CRAFTING;
        }
        else {
            if (this.inventory instanceof net.minecraft.world.entity.player.Inventory) {
                return InventoryType.PLAYER;
            }
            if (this.inventory instanceof DropperBlockEntity) {
                return InventoryType.DROPPER;
            }
            if (this.inventory instanceof DispenserBlockEntity) {
                return InventoryType.DISPENSER;
            }
            if (this.inventory instanceof BlastFurnaceBlockEntity) {
                return InventoryType.BLAST_FURNACE;
            }
            if (this.inventory instanceof SmokerBlockEntity) {
                return InventoryType.SMOKER;
            }
            if (this.inventory instanceof AbstractFurnaceBlockEntity) {
                return InventoryType.FURNACE;
            }
            if (this instanceof CraftInventoryEnchanting) {
                return InventoryType.ENCHANTING;
            }
            if (this.inventory instanceof BrewingStandBlockEntity) {
                return InventoryType.BREWING;
            }
            if (this.inventory instanceof final CraftInventoryCustom.MinecraftInventory minecraftInventory) {
                return minecraftInventory.getType();
            }
            final Container inventory = this.inventory;
            if (inventory instanceof final PaperInventoryCustomHolderContainer holderContainer) {
                return holderContainer.getType();
            }
            if (this.inventory instanceof PlayerEnderChestContainer) {
                return InventoryType.ENDER_CHEST;
            }
            if (this.inventory instanceof MerchantContainer) {
                return InventoryType.MERCHANT;
            }
            if (this instanceof CraftInventoryBeacon) {
                return InventoryType.BEACON;
            }
            if (this instanceof CraftInventoryAnvil) {
                return InventoryType.ANVIL;
            }
            if (this instanceof CraftInventorySmithing) {
                return InventoryType.SMITHING;
            }
            if (this.inventory instanceof Hopper) {
                return InventoryType.HOPPER;
            }
            if (this.inventory instanceof ShulkerBoxBlockEntity) {
                return InventoryType.SHULKER_BOX;
            }
            if (this.inventory instanceof BarrelBlockEntity) {
                return InventoryType.BARREL;
            }
            if (this.inventory instanceof LecternBlockEntity.LecternInventory) {
                return InventoryType.LECTERN;
            }
            if (this.inventory instanceof ChiseledBookShelfBlockEntity) {
                return InventoryType.CHISELED_BOOKSHELF;
            }
            if (this.inventory instanceof ShelfBlockEntity) {
                return InventoryType.SHELF;
            }
            if (this instanceof CraftInventoryLoom) {
                return InventoryType.LOOM;
            }
            if (this instanceof CraftInventoryCartography) {
                return InventoryType.CARTOGRAPHY;
            }
            if (this instanceof CraftInventoryGrindstone) {
                return InventoryType.GRINDSTONE;
            }
            if (this instanceof CraftInventoryStonecutter) {
                return InventoryType.STONECUTTER;
            }
            if (this.inventory instanceof ComposterBlock.EmptyContainer || this.inventory instanceof ComposterBlock.InputContainer || this.inventory instanceof ComposterBlock.OutputContainer) {
                return InventoryType.COMPOSTER;
            }
            if (this.inventory instanceof JukeboxBlockEntity) {
                return InventoryType.JUKEBOX;
            }
            if (this.inventory instanceof DecoratedPotBlockEntity) {
                return InventoryType.DECORATED_POT;
            }
            return InventoryType.CHEST;
        }
    }
    
    @Override
    public InventoryHolder getHolder() {
        return this.inventory.getOwner();
    }
    
    @Override
    public InventoryHolder getHolder(final boolean useSnapshot) {
        final Container inventory = this.inventory;
        InventoryHolder inventoryHolder;
        if (inventory instanceof final BlockEntity blockEntity) {
            inventoryHolder = blockEntity.getOwner(useSnapshot);
        }
        else {
            inventoryHolder = this.getHolder();
        }
        return inventoryHolder;
    }
    
    @Override
    public int getMaxStackSize() {
        return this.inventory.getMaxStackSize();
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.inventory.setMaxStackSize(size);
    }
    
    @Override
    public int hashCode() {
        return this.inventory.hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return obj instanceof CraftInventory && ((CraftInventory)obj).inventory.equals(this.inventory);
    }
    
    @Override
    public Location getLocation() {
        return this.inventory.getLocation();
    }
}
