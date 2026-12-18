// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;

public class InventoryClickEvent extends InventoryInteractEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ClickType click;
    private final InventoryAction action;
    private final InventoryType.SlotType slotType;
    private final int whichSlot;
    private final int rawSlot;
    private ItemStack current;
    private int hotbarKey;
    
    @ApiStatus.Internal
    public InventoryClickEvent(@NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action) {
        super(view);
        this.current = null;
        this.hotbarKey = -1;
        this.slotType = type;
        this.rawSlot = slot;
        this.whichSlot = view.convertSlot(slot);
        this.click = click;
        this.action = action;
    }
    
    @ApiStatus.Internal
    public InventoryClickEvent(@NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action, final int key) {
        this(view, type, slot, click, action);
        this.hotbarKey = key;
    }
    
    @NotNull
    public InventoryType.SlotType getSlotType() {
        return this.slotType;
    }
    
    @NotNull
    public ItemStack getCursor() {
        return this.getView().getCursor();
    }
    
    @Nullable
    public ItemStack getCurrentItem() {
        if (this.slotType == InventoryType.SlotType.OUTSIDE) {
            return this.current;
        }
        return this.getView().getItem(this.rawSlot);
    }
    
    public boolean isRightClick() {
        return this.click.isRightClick();
    }
    
    public boolean isLeftClick() {
        return this.click.isLeftClick();
    }
    
    public boolean isShiftClick() {
        return this.click.isShiftClick();
    }
    
    @Deprecated(since = "1.5.2")
    public void setCursor(@Nullable final ItemStack stack) {
        this.getView().setCursor(stack);
    }
    
    public void setCurrentItem(@Nullable final ItemStack stack) {
        if (this.slotType == InventoryType.SlotType.OUTSIDE) {
            this.current = stack;
        }
        else {
            this.getView().setItem(this.rawSlot, stack);
        }
    }
    
    @Nullable
    public Inventory getClickedInventory() {
        return this.getView().getInventory(this.rawSlot);
    }
    
    public int getSlot() {
        return this.whichSlot;
    }
    
    public int getRawSlot() {
        return this.rawSlot;
    }
    
    public int getHotbarButton() {
        return this.hotbarKey;
    }
    
    @NotNull
    public InventoryAction getAction() {
        return this.action;
    }
    
    @NotNull
    public ClickType getClick() {
        return this.click;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return InventoryClickEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryClickEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
