// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class PlayerRecipeBookSettingsChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final RecipeBookType recipeBookType;
    private final boolean open;
    private final boolean filtering;
    
    @ApiStatus.Internal
    public PlayerRecipeBookSettingsChangeEvent(@NotNull final Player player, @NotNull final RecipeBookType recipeBookType, final boolean open, final boolean filtering) {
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
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerRecipeBookSettingsChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerRecipeBookSettingsChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum RecipeBookType
    {
        CRAFTING, 
        FURNACE, 
        BLAST_FURNACE, 
        SMOKER;
    }
}
