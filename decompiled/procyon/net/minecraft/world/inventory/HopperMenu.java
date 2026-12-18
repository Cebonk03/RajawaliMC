// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.SimpleContainer;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.Container;

public class HopperMenu extends AbstractContainerMenu
{
    public static final int CONTAINER_SIZE = 5;
    private final Container hopper;
    @Nullable
    private CraftInventoryView view;
    private final Inventory inventory;
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventory inventory = new CraftInventory(this.hopper);
        return this.view = new CraftInventoryView(this.inventory.player.getBukkitEntity(), (I)inventory, (T)this);
    }
    
    public HopperMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5));
    }
    
    public HopperMenu(final int containerId, final Inventory playerInventory, final Container container) {
        super(MenuType.HOPPER, containerId);
        this.view = null;
        this.hopper = container;
        this.inventory = playerInventory;
        AbstractContainerMenu.checkContainerSize(container, 5);
        container.startOpen(playerInventory.player);
        for (int i = 0; i < 5; ++i) {
            this.addSlot(new Slot(container, i, 44 + i * 18, 20));
        }
        this.addStandardInventorySlots(playerInventory, 8, 51);
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.hopper.stillValid(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex < this.hopper.getContainerSize()) {
                if (!this.moveItemStackTo(item, this.hopper.getContainerSize(), super.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 0, this.hopper.getContainerSize(), false)) {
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
        this.hopper.stopOpen(player);
    }
}
