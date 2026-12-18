// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ContainerUser;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.Container;

public abstract class AbstractMountInventoryMenu extends AbstractContainerMenu
{
    protected final Container mountContainer;
    public final LivingEntity mount;
    public static final int SLOT_SADDLE = 0;
    public static final int SLOT_BODY_ARMOR = 1;
    public static final int SLOT_INVENTORY_START = 2;
    protected static final int INVENTORY_ROWS = 3;
    @Nullable
    private CraftInventoryView view;
    private final Inventory inventory;
    
    @Override
    public InventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        return this.view = new CraftInventoryView(this.inventory.player.getBukkitEntity(), (I)this.mountContainer.getOwner().getInventory(), (T)this);
    }
    
    protected AbstractMountInventoryMenu(final int containerId, final Inventory playerInventory, final Container mountContainer, final LivingEntity mount) {
        super(null, containerId);
        this.inventory = playerInventory;
        this.mountContainer = mountContainer;
        this.mount = mount;
        mountContainer.startOpen(playerInventory.player);
    }
    
    protected abstract boolean hasInventoryChanged(final Container p0);
    
    @Override
    public boolean stillValid(final Player player) {
        return !this.hasInventoryChanged(this.mountContainer) && this.mountContainer.stillValid(player) && this.mount.isAlive() && player.isWithinEntityInteractionRange(this.mount, 4.0);
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        this.mountContainer.stopOpen(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            final int i = 2 + this.mountContainer.getContainerSize();
            if (slotIndex < i) {
                if (!this.moveItemStackTo(item, i, super.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (this.getSlot(1).mayPlace(item) && !this.getSlot(1).hasItem()) {
                if (!this.moveItemStackTo(item, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (this.getSlot(0).mayPlace(item) && !this.getSlot(0).hasItem()) {
                if (!this.moveItemStackTo(item, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (this.mountContainer.getContainerSize() == 0 || !this.moveItemStackTo(item, 2, i, false)) {
                final int i2 = i + 27;
                final int i3 = i2 + 9;
                if (slotIndex >= i2 && slotIndex < i3) {
                    if (!this.moveItemStackTo(item, i, i2, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= i && slotIndex < i2) {
                    if (!this.moveItemStackTo(item, i2, i3, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.moveItemStackTo(item, i2, i2, false)) {
                    return ItemStack.EMPTY;
                }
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
    
    public static int getInventorySize(final int inventoryColumns) {
        return inventoryColumns * 3;
    }
}
