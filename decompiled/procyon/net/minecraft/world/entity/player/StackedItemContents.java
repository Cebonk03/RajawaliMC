// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import net.minecraft.world.item.crafting.PlacementInfo;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import io.papermc.paper.inventory.recipe.StackedContentsExtrasMap;
import io.papermc.paper.inventory.recipe.ItemOrExact;

public class StackedItemContents
{
    private final StackedContents<ItemOrExact> raw;
    private StackedContentsExtrasMap extrasMap;
    
    public StackedItemContents() {
        this.raw = new StackedContents<ItemOrExact>();
    }
    
    public void initializeExtras(final Recipe<?> recipe, final CraftingInput input) {
        if (this.extrasMap == null) {
            this.extrasMap = new StackedContentsExtrasMap(this.raw);
        }
        this.extrasMap.initialize(recipe);
        if (input != null) {
            this.extrasMap.accountInput(input);
        }
    }
    
    public void resetExtras() {
        if (this.extrasMap != null && !this.raw.amounts.isEmpty()) {
            this.extrasMap.resetExtras();
        }
    }
    
    public void accountSimpleStack(final ItemStack stack) {
        if (this.extrasMap != null && this.extrasMap.accountStack(stack, Math.min(64, stack.getCount()))) {
            return;
        }
        if (Inventory.isUsableForCrafting(stack)) {
            this.accountStack(stack);
        }
    }
    
    public void accountStack(final ItemStack stack) {
        this.accountStack(stack, stack.getMaxStackSize());
    }
    
    public void accountStack(final ItemStack stack, final int maxStackSize) {
        if (!stack.isEmpty()) {
            final int min = Math.min(maxStackSize, stack.getCount());
            if (this.extrasMap != null && !stack.getComponentsPatch().isEmpty() && this.extrasMap.accountStack(stack, min)) {
                return;
            }
            this.raw.account(new ItemOrExact.Item(stack.getItemHolder()), min);
        }
    }
    
    public boolean canCraft(final Recipe<?> recipe, final StackedContents.Output<ItemOrExact> output) {
        return this.canCraft(recipe, 1, output);
    }
    
    public boolean canCraft(final Recipe<?> recipe, final int maxCount, final StackedContents.Output<ItemOrExact> output) {
        final PlacementInfo placementInfo = recipe.placementInfo();
        return !placementInfo.isImpossibleToPlace() && this.canCraft(placementInfo.ingredients(), maxCount, output);
    }
    
    public boolean canCraft(final List<? extends StackedContents.IngredientInfo<ItemOrExact>> ingredients, final StackedContents.Output<ItemOrExact> output) {
        return this.canCraft(ingredients, 1, output);
    }
    
    private boolean canCraft(final List<? extends StackedContents.IngredientInfo<ItemOrExact>> ingredients, final int maxCount, final StackedContents.Output<ItemOrExact> output) {
        return this.raw.tryPick(ingredients, maxCount, output);
    }
    
    public int getBiggestCraftableStack(final Recipe<?> recipe, final StackedContents.Output<ItemOrExact> output) {
        return this.getBiggestCraftableStack(recipe, Integer.MAX_VALUE, output);
    }
    
    public int getBiggestCraftableStack(final Recipe<?> recipe, final int maxCount, final StackedContents.Output<ItemOrExact> output) {
        return this.raw.tryPickAll(recipe.placementInfo().ingredients(), maxCount, output);
    }
    
    public void clear() {
        this.raw.clear();
    }
}
