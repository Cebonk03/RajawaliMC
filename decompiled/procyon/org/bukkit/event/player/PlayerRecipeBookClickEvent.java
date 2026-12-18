// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.bukkit.inventory.CraftingRecipe;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Recipe;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;

@Deprecated(forRemoval = true)
@Warning
public class PlayerRecipeBookClickEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Recipe originalRecipe;
    private Recipe recipe;
    private boolean shiftClick;
    
    @ApiStatus.Internal
    public PlayerRecipeBookClickEvent(@NotNull final Player player, @NotNull final Recipe recipe, final boolean shiftClick) {
        super(player);
        this.originalRecipe = recipe;
        this.recipe = recipe;
        this.shiftClick = shiftClick;
    }
    
    @NotNull
    public Recipe getOriginalRecipe() {
        return this.originalRecipe;
    }
    
    @NotNull
    public Recipe getRecipe() {
        return this.recipe;
    }
    
    public void setRecipe(@NotNull final Recipe recipe) {
        Preconditions.checkArgument(recipe != null, (Object)"recipe cannot be null");
        if (this.originalRecipe instanceof CraftingRecipe) {
            Preconditions.checkArgument(recipe instanceof CraftingRecipe, (Object)"provided recipe must be a crafting recipe");
        }
        else {
            Preconditions.checkArgument(this.originalRecipe.getClass() == recipe.getClass(), (Object)"provided recipe must be of the same type as original recipe");
        }
        this.recipe = recipe;
    }
    
    public boolean isShiftClick() {
        return this.shiftClick;
    }
    
    public void setShiftClick(final boolean shiftClick) {
        this.shiftClick = shiftClick;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerRecipeBookClickEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerRecipeBookClickEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
