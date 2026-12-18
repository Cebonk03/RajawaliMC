// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class FoodLevelChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private int level;
    private final ItemStack item;
    private boolean cancelled;
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    @ApiStatus.Internal
    public FoodLevelChangeEvent(@NotNull final HumanEntity human, final int level) {
        this(human, level, null);
    }
    
    @ApiStatus.Internal
    public FoodLevelChangeEvent(@NotNull final HumanEntity human, final int level, @Nullable final ItemStack item) {
        super(human);
        this.level = level;
        this.item = item;
    }
    
    @NotNull
    @Override
    public HumanEntity getEntity() {
        return (HumanEntity)this.entity;
    }
    
    @Nullable
    public ItemStack getItem() {
        return (this.item == null) ? null : this.item.clone();
    }
    
    public int getFoodLevel() {
        return this.level;
    }
    
    public void setFoodLevel(int level) {
        if (level < 0) {
            level = 0;
        }
        this.level = level;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return FoodLevelChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return FoodLevelChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
