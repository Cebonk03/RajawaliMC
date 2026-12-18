// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import java.util.Set;
import org.bukkit.inventory.ItemStack;
import java.util.Map;
import org.bukkit.event.HandlerList;

public class InventoryDragEvent extends InventoryInteractEvent
{
    private static final HandlerList HANDLER_LIST;
    private final DragType type;
    private final Map<Integer, ItemStack> addedItems;
    private final Set<Integer> containerSlots;
    private final ItemStack oldCursor;
    private ItemStack newCursor;
    
    @ApiStatus.Internal
    public InventoryDragEvent(@NotNull final InventoryView view, @Nullable final ItemStack newCursor, @NotNull final ItemStack oldCursor, final boolean right, @NotNull final Map<Integer, ItemStack> slots) {
        super(view);
        this.type = (right ? DragType.SINGLE : DragType.EVEN);
        this.newCursor = newCursor;
        this.oldCursor = oldCursor;
        this.addedItems = slots;
        final ImmutableSet.Builder<Integer> b = ImmutableSet.builder();
        for (final Integer slot : slots.keySet()) {
            b.add(view.convertSlot(slot));
        }
        this.containerSlots = b.build();
    }
    
    @NotNull
    public DragType getType() {
        return this.type;
    }
    
    @Nullable
    public ItemStack getCursor() {
        return this.newCursor;
    }
    
    public void setCursor(@Nullable final ItemStack newCursor) {
        this.newCursor = newCursor;
    }
    
    @NotNull
    public ItemStack getOldCursor() {
        return this.oldCursor.clone();
    }
    
    @NotNull
    public Map<Integer, ItemStack> getNewItems() {
        return Collections.unmodifiableMap((Map<? extends Integer, ? extends ItemStack>)this.addedItems);
    }
    
    @NotNull
    public Set<Integer> getRawSlots() {
        return Collections.unmodifiableSet((Set<? extends Integer>)this.addedItems.keySet());
    }
    
    @NotNull
    public Set<Integer> getInventorySlots() {
        return this.containerSlots;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return InventoryDragEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryDragEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
