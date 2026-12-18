// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ContainerUser;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import net.minecraft.world.CompoundContainer;
import org.bukkit.craftbukkit.inventory.CraftInventoryPlayer;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.Container;

public class ChestMenu extends AbstractContainerMenu
{
    private final Container container;
    private final int containerRows;
    @Nullable
    private CraftInventoryView view;
    private final Inventory inventory;
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        CraftInventory inventory;
        if (this.container instanceof final Inventory inventory2) {
            inventory = new CraftInventoryPlayer(inventory2);
        }
        else if (this.container instanceof final CompoundContainer compoundContainer) {
            inventory = new CraftInventoryDoubleChest(compoundContainer);
        }
        else {
            inventory = new CraftInventory(this.container);
        }
        return this.view = new CraftInventoryView(this.inventory.player.getBukkitEntity(), (I)inventory, (T)this);
    }
    
    @Override
    public void startOpen() {
        this.container.startOpen(this.inventory.player);
    }
    
    private ChestMenu(final MenuType<?> type, final int containerId, final Inventory playerInventory, final int rows) {
        this(type, containerId, playerInventory, new SimpleContainer(9 * rows), rows);
    }
    
    public static ChestMenu oneRow(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, containerId, playerInventory, 1);
    }
    
    public static ChestMenu oneRow(final int syncId, final Inventory playerInventory, final Container inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, syncId, playerInventory, inventory, 1);
    }
    
    public static ChestMenu twoRows(final int syncId, final Inventory playerInventory, final Container inventory) {
        return new ChestMenu(MenuType.GENERIC_9x2, syncId, playerInventory, inventory, 2);
    }
    
    public static ChestMenu fourRows(final int syncId, final Inventory playerInventory, final Container inventory) {
        return new ChestMenu(MenuType.GENERIC_9x4, syncId, playerInventory, inventory, 4);
    }
    
    public static ChestMenu fiveRows(final int syncId, final Inventory playerInventory, final Container inventory) {
        return new ChestMenu(MenuType.GENERIC_9x5, syncId, playerInventory, inventory, 5);
    }
    
    public static ChestMenu twoRows(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x2, containerId, playerInventory, 2);
    }
    
    public static ChestMenu threeRows(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x3, containerId, playerInventory, 3);
    }
    
    public static ChestMenu fourRows(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x4, containerId, playerInventory, 4);
    }
    
    public static ChestMenu fiveRows(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x5, containerId, playerInventory, 5);
    }
    
    public static ChestMenu sixRows(final int containerId, final Inventory playerInventory) {
        return new ChestMenu(MenuType.GENERIC_9x6, containerId, playerInventory, 6);
    }
    
    public static ChestMenu threeRows(final int containerId, final Inventory playerInventory, final Container container) {
        return new ChestMenu(MenuType.GENERIC_9x3, containerId, playerInventory, container, 3);
    }
    
    public static ChestMenu sixRows(final int containerId, final Inventory playerInventory, final Container container) {
        return new ChestMenu(MenuType.GENERIC_9x6, containerId, playerInventory, container, 6);
    }
    
    public ChestMenu(final MenuType<?> type, final int containerId, final Inventory playerInventory, final Container container, final int rows) {
        super(type, containerId);
        this.view = null;
        AbstractContainerMenu.checkContainerSize(container, rows * 9);
        this.container = container;
        this.containerRows = rows;
        this.inventory = playerInventory;
        final int i = 18;
        this.addChestGrid(container, 8, 18);
        final int i2 = 18 + this.containerRows * 18 + 13;
        this.addStandardInventorySlots(playerInventory, 8, i2);
    }
    
    private void addChestGrid(final Container container, final int x, final int y) {
        for (int i = 0; i < this.containerRows; ++i) {
            for (int i2 = 0; i2 < 9; ++i2) {
                this.addSlot(new Slot(container, i2 + i * 9, x + i2 * 18, y + i * 18));
            }
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.container.stillValid(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex < this.containerRows * 9) {
                if (!this.moveItemStackTo(item, this.containerRows * 9, super.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 0, this.containerRows * 9, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
        }
        return itemStack;
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
    
    public Container getContainer() {
        return this.container;
    }
    
    public int getRowCount() {
        return this.containerRows;
    }
}
