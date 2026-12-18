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
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.Container;

public class ShulkerBoxMenu extends AbstractContainerMenu
{
    private static final int CONTAINER_SIZE = 27;
    private final Container container;
    @Nullable
    private CraftInventoryView view;
    private final Inventory inventory;
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        return this.view = new CraftInventoryView(this.inventory.player.getBukkitEntity(), (I)new CraftInventory(this.container), (T)this);
    }
    
    @Override
    public void startOpen() {
        this.container.startOpen(this.inventory.player);
    }
    
    public ShulkerBoxMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(27));
    }
    
    public ShulkerBoxMenu(final int containerId, final Inventory playerInventory, final Container container) {
        super(MenuType.SHULKER_BOX, containerId);
        AbstractContainerMenu.checkContainerSize(container, 27);
        this.container = container;
        this.inventory = playerInventory;
        final int i = 3;
        final int i2 = 9;
        for (int i3 = 0; i3 < 3; ++i3) {
            for (int i4 = 0; i4 < 9; ++i4) {
                this.addSlot(new ShulkerBoxSlot(container, i4 + i3 * 9, 8 + i4 * 18, 18 + i3 * 18));
            }
        }
        this.addStandardInventorySlots(playerInventory, 8, 84);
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
            if (slotIndex < this.container.getContainerSize()) {
                if (!this.moveItemStackTo(item, this.container.getContainerSize(), super.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 0, this.container.getContainerSize(), false)) {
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
}
