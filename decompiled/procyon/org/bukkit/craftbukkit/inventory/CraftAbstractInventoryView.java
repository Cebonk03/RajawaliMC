// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.jetbrains.annotations.NotNull;
import org.bukkit.event.inventory.InventoryType;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.player.Player;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.Containers;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.InventoryView;

public abstract class CraftAbstractInventoryView implements InventoryView
{
    @Override
    public void setItem(final int slot, @Nullable final ItemStack item) {
        final Inventory inventory = this.getInventory(slot);
        if (inventory != null) {
            inventory.setItem(this.convertSlot(slot), item);
        }
        else if (item != null) {
            final Player handle = ((CraftHumanEntity)this.getPlayer()).getHandle();
            Containers.dropItemStack(handle.level(), handle.getX(), handle.getY(), handle.getZ(), CraftItemStack.asNMSCopy(item));
        }
    }
    
    @Nullable
    @Override
    public ItemStack getItem(final int slot) {
        final Inventory inventory = this.getInventory(slot);
        return (inventory == null) ? null : inventory.getItem(this.convertSlot(slot));
    }
    
    @Override
    public void setCursor(@Nullable final ItemStack item) {
        this.getPlayer().setItemOnCursor(item);
    }
    
    @Nullable
    @Override
    public ItemStack getCursor() {
        return this.getPlayer().getItemOnCursor();
    }
    
    @Nullable
    @Override
    public Inventory getInventory(final int rawSlot) {
        if (rawSlot == -999 || rawSlot == -1) {
            return null;
        }
        Preconditions.checkArgument(rawSlot >= 0, "Negative, non outside slot %s", rawSlot);
        Preconditions.checkArgument(rawSlot < this.countSlots(), "Slot %s greater than inventory slot count", rawSlot);
        if (rawSlot < this.getTopInventory().getSize()) {
            return this.getTopInventory();
        }
        return this.getBottomInventory();
    }
    
    @Override
    public int convertSlot(final int rawSlot) {
        final int numInTop = this.getTopInventory().getSize();
        if (rawSlot < numInTop) {
            return rawSlot;
        }
        int slot = rawSlot - numInTop;
        if (this.getType() == InventoryType.CRAFTING || this.getType() == InventoryType.CREATIVE) {
            if (slot < 4) {
                return 39 - slot;
            }
            if (slot > 39) {
                return slot;
            }
            slot -= 4;
        }
        if (slot >= 27) {
            slot -= 27;
        }
        else {
            slot += 9;
        }
        return slot;
    }
    
    @NotNull
    @Override
    public InventoryType.SlotType getSlotType(final int slot) {
        InventoryType.SlotType type = InventoryType.SlotType.CONTAINER;
        if (slot >= 0 && slot < this.getTopInventory().getSize()) {
            switch (this.getType()) {
                case BLAST_FURNACE:
                case FURNACE:
                case SMOKER: {
                    if (slot == 2) {
                        type = InventoryType.SlotType.RESULT;
                        break;
                    }
                    if (slot == 1) {
                        type = InventoryType.SlotType.FUEL;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case BREWING: {
                    if (slot == 3) {
                        type = InventoryType.SlotType.FUEL;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case ENCHANTING: {
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case WORKBENCH:
                case CRAFTING: {
                    if (slot == 0) {
                        type = InventoryType.SlotType.RESULT;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case BEACON: {
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case ANVIL:
                case CARTOGRAPHY:
                case GRINDSTONE:
                case MERCHANT: {
                    if (slot == 2) {
                        type = InventoryType.SlotType.RESULT;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case STONECUTTER: {
                    if (slot == 1) {
                        type = InventoryType.SlotType.RESULT;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
                case LOOM:
                case SMITHING:
                case SMITHING_NEW: {
                    if (slot == 3) {
                        type = InventoryType.SlotType.RESULT;
                        break;
                    }
                    type = InventoryType.SlotType.CRAFTING;
                    break;
                }
            }
        }
        else if (slot < 0) {
            type = InventoryType.SlotType.OUTSIDE;
        }
        else if (this.getType() == InventoryType.CRAFTING) {
            if (slot < 9) {
                type = InventoryType.SlotType.ARMOR;
            }
            else if (slot > 35) {
                type = InventoryType.SlotType.QUICKBAR;
            }
        }
        else if (slot >= this.countSlots() - 14) {
            type = InventoryType.SlotType.QUICKBAR;
        }
        return type;
    }
    
    @Override
    public void open() {
        this.getPlayer().openInventory(this);
    }
    
    @Override
    public void close() {
        this.getPlayer().closeInventory();
    }
    
    @Override
    public int countSlots() {
        return this.getTopInventory().getSize() + this.getBottomInventory().getSize();
    }
    
    @Override
    public boolean setProperty(@NotNull final Property prop, final int value) {
        return this.getPlayer().setWindowProperty(prop, value);
    }
}
