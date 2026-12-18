// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.inventory.InventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import net.minecraft.world.Container;

public class DispenserMenu extends AbstractContainerMenu
{
    private static final int SLOT_COUNT = 9;
    private static final int INV_SLOT_START = 9;
    private static final int INV_SLOT_END = 36;
    private static final int USE_ROW_SLOT_START = 36;
    private static final int USE_ROW_SLOT_END = 45;
    public final Container dispenser;
    @Nullable
    private CraftInventoryView view;
    private final Inventory inventory;
    
    public DispenserMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(9));
    }
    
    public DispenserMenu(final int containerId, final Inventory playerInventory, final Container container) {
        super(MenuType.GENERIC_3x3, containerId);
        this.view = null;
        this.inventory = playerInventory;
        AbstractContainerMenu.checkContainerSize(container, 9);
        (this.dispenser = container).startOpen(playerInventory.player);
        this.add3x3GridSlots(container, 62, 17);
        this.addStandardInventorySlots(playerInventory, 8, 84);
    }
    
    protected void add3x3GridSlots(final Container container, final int x, final int y) {
        for (int i = 0; i < 3; ++i) {
            for (int i2 = 0; i2 < 3; ++i2) {
                final int i3 = i2 + i * 3;
                this.addSlot(new Slot(container, i3, x + i2 * 18, y + i * 18));
            }
        }
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.dispenser.stillValid(player);
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex < 9) {
                if (!this.moveItemStackTo(item, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
        }
        return itemStack;
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        this.dispenser.stopOpen(player);
    }
    
    @Override
    public CraftInventoryView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventory inventory = new CraftInventory(this.dispenser);
        return this.view = new CraftInventoryView(this.inventory.player.getBukkitEntity(), (I)inventory, (T)this);
    }
}
