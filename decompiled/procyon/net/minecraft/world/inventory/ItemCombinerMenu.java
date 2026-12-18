// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.SimpleContainer;
import java.util.Iterator;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

public abstract class ItemCombinerMenu extends AbstractContainerMenu
{
    private static final int INVENTORY_SLOTS_PER_ROW = 9;
    private static final int INVENTORY_ROWS = 3;
    private static final int INPUT_SLOT_START = 0;
    protected final ContainerLevelAccess access;
    protected final Player player;
    protected final Container inputSlots;
    protected final ResultContainer resultSlots;
    private final int resultSlotIndex;
    
    protected boolean mayPickup(final Player player, final boolean hasStack) {
        return true;
    }
    
    protected abstract void onTake(final Player p0, final ItemStack p1);
    
    protected abstract boolean isValidBlock(final BlockState p0);
    
    public ItemCombinerMenu(final MenuType<?> menuType, final int containerId, final Inventory inventory, final ContainerLevelAccess access, final ItemCombinerMenuSlotDefinition slotDefinition) {
        super(menuType, containerId);
        this.access = access;
        this.resultSlots = new ResultContainer(this.createBlockHolder(this.access)) {
            @Override
            public void setChanged() {
                ItemCombinerMenu.this.slotsChanged(this);
            }
        };
        this.player = inventory.player;
        this.inputSlots = this.createContainer(slotDefinition.getNumOfInputSlots());
        this.resultSlotIndex = slotDefinition.getResultSlotIndex();
        this.createInputSlots(slotDefinition);
        this.createResultSlot(slotDefinition);
        this.addStandardInventorySlots(inventory, 8, 84);
    }
    
    private void createInputSlots(final ItemCombinerMenuSlotDefinition slotDefinition) {
        for (final ItemCombinerMenuSlotDefinition.SlotDefinition slotDefinition2 : slotDefinition.getSlots()) {
            this.addSlot(new Slot(this, this.inputSlots, slotDefinition2.slotIndex(), slotDefinition2.x(), slotDefinition2.y()) {
                @Override
                public boolean mayPlace(final ItemStack stack) {
                    return slotDefinition2.mayPlace().test(stack);
                }
            });
        }
    }
    
    private void createResultSlot(final ItemCombinerMenuSlotDefinition slotDefinition) {
        this.addSlot(new Slot(this.resultSlots, slotDefinition.getResultSlot().slotIndex(), slotDefinition.getResultSlot().x(), slotDefinition.getResultSlot().y()) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return false;
            }
            
            @Override
            public boolean mayPickup(final Player player) {
                return ItemCombinerMenu.this.mayPickup(player, this.hasItem());
            }
            
            @Override
            public void onTake(final Player player, final ItemStack stack) {
                ItemCombinerMenu.this.onTake(player, stack);
            }
        });
    }
    
    public abstract void createResult();
    
    private SimpleContainer createContainer(final int size) {
        return new SimpleContainer(this.createBlockHolder(this.access), size) {
            @Override
            public void setChanged() {
                super.setChanged();
                ItemCombinerMenu.this.slotsChanged(this);
            }
        };
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == this.inputSlots) {
            this.createResult();
            CraftEventFactory.callPrepareResultEvent(this, (this instanceof SmithingMenu) ? 3 : 2);
        }
    }
    
    @Override
    public void removed(final Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputSlots));
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return !super.checkReachable || this.access.evaluate((level, pos) -> this.isValidBlock(level.getBlockState(pos)) && player.isWithinBlockInteractionRange(pos, 4.0), Boolean.valueOf(true));
    }
    
    @Override
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            final int inventorySlotStart = this.getInventorySlotStart();
            final int useRowEnd = this.getUseRowEnd();
            if (slotIndex == this.getResultSlot()) {
                if (!this.moveItemStackTo(item, inventorySlotStart, useRowEnd, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex >= 0 && slotIndex < this.getResultSlot()) {
                if (!this.moveItemStackTo(item, inventorySlotStart, useRowEnd, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (this.canMoveIntoInputSlots(item) && slotIndex >= this.getInventorySlotStart() && slotIndex < this.getUseRowEnd()) {
                if (!this.moveItemStackTo(item, 0, this.getResultSlot(), false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= this.getInventorySlotStart() && slotIndex < this.getInventorySlotEnd()) {
                if (!this.moveItemStackTo(item, this.getUseRowStart(), this.getUseRowEnd(), false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex >= this.getUseRowStart() && slotIndex < this.getUseRowEnd() && !this.moveItemStackTo(item, this.getInventorySlotStart(), this.getInventorySlotEnd(), false)) {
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
    
    protected boolean canMoveIntoInputSlots(final ItemStack stack) {
        return true;
    }
    
    public int getResultSlot() {
        return this.resultSlotIndex;
    }
    
    private int getInventorySlotStart() {
        return this.getResultSlot() + 1;
    }
    
    private int getInventorySlotEnd() {
        return this.getInventorySlotStart() + 27;
    }
    
    private int getUseRowStart() {
        return this.getInventorySlotEnd();
    }
    
    private int getUseRowEnd() {
        return this.getUseRowStart() + 9;
    }
}
