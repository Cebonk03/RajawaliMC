/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.HumanEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FoodLevelChangeEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private int level;
    private final ItemStack item;
    private boolean cancelled;
    private static transient /* synthetic */ String vVFpmySvyI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.21.5", forRemoval=true)
    @ApiStatus.Internal
    public FoodLevelChangeEvent(@NotNull HumanEntity human, int level) {
        this(human, level, null);
    }

    @ApiStatus.Internal
    public FoodLevelChangeEvent(@NotNull HumanEntity human, int level, @Nullable ItemStack item) {
        super(human);
        this.level = level;
        this.item = item;
    }

    @Override
    @NotNull
    public HumanEntity getEntity() {
        return (HumanEntity)this.entity;
    }

    @Nullable
    public ItemStack getItem() {
        return this.item == null ? null : this.item.clone();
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
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

