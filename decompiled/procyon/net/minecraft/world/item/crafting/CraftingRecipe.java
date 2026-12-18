// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.Item;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public interface CraftingRecipe extends Recipe<CraftingInput>
{
    default RecipeType<CraftingRecipe> getType() {
        return RecipeType.CRAFTING;
    }
    
    RecipeSerializer<? extends CraftingRecipe> getSerializer();
    
    CraftingBookCategory category();
    
    default NonNullList<ItemStack> getRemainingItems(final CraftingInput input) {
        return defaultCraftingReminder(input);
    }
    
    default NonNullList<ItemStack> defaultCraftingReminder(final CraftingInput input) {
        final NonNullList<ItemStack> list = new InternalBackedNonNullList(input.size());
        for (int i = 0; i < list.size(); ++i) {
            final Item item = input.getItem(i).getItem();
            list.set(i, item.getCraftingRemainder());
        }
        return list;
    }
    
    default RecipeBookCategory recipeBookCategory() {
        return switch (this.category()) {
            default -> throw new MatchException(null, null);
            case BUILDING -> RecipeBookCategories.CRAFTING_BUILDING_BLOCKS;
            case EQUIPMENT -> RecipeBookCategories.CRAFTING_EQUIPMENT;
            case REDSTONE -> RecipeBookCategories.CRAFTING_REDSTONE;
            case MISC -> RecipeBookCategories.CRAFTING_MISC;
        };
    }
}
