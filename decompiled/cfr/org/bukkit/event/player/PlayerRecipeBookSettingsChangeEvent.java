/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerRecipeBookSettingsChangeEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final RecipeBookType recipeBookType;
    private final boolean open;
    private final boolean filtering;
    private static transient /* synthetic */ String MHTrVCgbkw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerRecipeBookSettingsChangeEvent(@NotNull Player player, @NotNull RecipeBookType recipeBookType, boolean open, boolean filtering) {
        super(player);
        this.recipeBookType = recipeBookType;
        this.open = open;
        this.filtering = filtering;
    }

    @NotNull
    public RecipeBookType getRecipeBookType() {
        return this.recipeBookType;
    }

    public boolean isOpen() {
        return this.open;
    }

    public boolean isFiltering() {
        return this.filtering;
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

    public static enum RecipeBookType {
        CRAFTING,
        FURNACE,
        BLAST_FURNACE,
        SMOKER;

    }
}

