// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;

public abstract class AbstractCraftingMenu extends RecipeBookMenu
{
    private final int width;
    private final int height;
    public final TransientCraftingContainer craftSlots;
    public final ResultContainer resultSlots;
    
    public AbstractCraftingMenu(final MenuType<?> menuType, final int containerId, final int width, final int height, final Inventory playerInventory) {
        super(menuType, containerId);
        this.resultSlots = new ResultContainer();
        this.width = width;
        this.height = height;
        this.craftSlots = new TransientCraftingContainer(this, width, height, playerInventory.player);
        this.craftSlots.resultInventory = this.resultSlots;
    }
    
    protected Slot addResultSlot(final Player player, final int x, final int y) {
        return this.addSlot(new ResultSlot(player, this.craftSlots, this.resultSlots, 0, x, y));
    }
    
    protected void addCraftingGridSlots(final int x, final int y) {
        for (int i = 0; i < this.width; ++i) {
            for (int i2 = 0; i2 < this.height; ++i2) {
                this.addSlot(new Slot(this.craftSlots, i2 + i * this.width, x + i2 * 18, y + i * 18));
            }
        }
    }
    
    @Override
    public PostPlaceAction handlePlacement(final boolean useMaxItems, final boolean isCreative, final RecipeHolder<?> recipe, final ServerLevel level, final Inventory playerInventory) {
        final RecipeHolder<CraftingRecipe> recipeHolder = (RecipeHolder<CraftingRecipe>)recipe;
        this.beginPlacingRecipe();
        PostPlaceAction var8;
        try {
            final List<Slot> inputGridSlots = this.getInputGridSlots();
            var8 = ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<CraftingRecipe>() {
                @Override
                public void fillCraftSlotsStackedContents(final StackedItemContents stackedItemContents) {
                    AbstractCraftingMenu.this.fillCraftSlotsStackedContents(stackedItemContents);
                }
                
                @Override
                public void clearCraftingContent() {
                    AbstractCraftingMenu.this.resultSlots.clearContent();
                    AbstractCraftingMenu.this.craftSlots.clearContent();
                }
                
                @Override
                public boolean recipeMatches(final RecipeHolder<CraftingRecipe> recipe1) {
                    return recipe1.value().matches(AbstractCraftingMenu.this.craftSlots.asCraftInput(), AbstractCraftingMenu.this.owner().level());
                }
            }, this.width, this.height, inputGridSlots, inputGridSlots, playerInventory, recipeHolder, useMaxItems, isCreative);
        }
        finally {
            this.finishPlacingRecipe(level, (RecipeHolder<CraftingRecipe>)recipe);
        }
        return var8;
    }
    
    protected void beginPlacingRecipe() {
    }
    
    protected void finishPlacingRecipe(final ServerLevel level, final RecipeHolder<CraftingRecipe> recipe) {
    }
    
    public abstract Slot getResultSlot();
    
    public abstract List<Slot> getInputGridSlots();
    
    public int getGridWidth() {
        return this.width;
    }
    
    public int getGridHeight() {
        return this.height;
    }
    
    protected abstract Player owner();
    
    @Override
    public void fillCraftSlotsStackedContents(final StackedItemContents stackedItemContents) {
        this.craftSlots.fillStackedContents(stackedItemContents);
    }
}
