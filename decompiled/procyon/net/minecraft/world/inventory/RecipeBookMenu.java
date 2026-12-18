// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;

public abstract class RecipeBookMenu extends AbstractContainerMenu
{
    public RecipeBookMenu(final MenuType<?> menuType, final int containerId) {
        super(menuType, containerId);
    }
    
    public abstract PostPlaceAction handlePlacement(final boolean p0, final boolean p1, final RecipeHolder<?> p2, final ServerLevel p3, final Inventory p4);
    
    public abstract void fillCraftSlotsStackedContents(final StackedItemContents p0);
    
    public abstract RecipeBookType getRecipeBookType();
    
    public enum PostPlaceAction
    {
        NOTHING, 
        PLACE_GHOST_RECIPE;
    }
}
