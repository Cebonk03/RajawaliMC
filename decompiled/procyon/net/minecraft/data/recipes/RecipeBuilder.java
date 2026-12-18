// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.advancements.Criterion;
import net.minecraft.resources.Identifier;

public interface RecipeBuilder
{
    public static final Identifier ROOT_RECIPE_ADVANCEMENT = Identifier.withDefaultNamespace("recipes/root");
    
    RecipeBuilder unlockedBy(final String p0, final Criterion<?> p1);
    
    RecipeBuilder group(final String p0);
    
    Item getResult();
    
    void save(final RecipeOutput p0, final ResourceKey<Recipe<?>> p1);
    
    default void save(final RecipeOutput recipeOutput) {
        this.save(recipeOutput, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, getDefaultRecipeId(this.getResult())));
    }
    
    default void save(final RecipeOutput recipeOutput, final String id) {
        final Identifier defaultRecipeId = getDefaultRecipeId(this.getResult());
        final Identifier identifier = Identifier.parse(id);
        if (identifier.equals(defaultRecipeId)) {
            throw new IllegalStateException("Recipe " + id + " should remove its 'save' argument as it is equal to default one");
        }
        this.save(recipeOutput, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, identifier));
    }
    
    default Identifier getDefaultRecipeId(final ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem());
    }
    
    default CraftingBookCategory determineBookCategory(final RecipeCategory category) {
        return switch (category) {
            case BUILDING_BLOCKS -> CraftingBookCategory.BUILDING;
            case TOOLS,  COMBAT -> CraftingBookCategory.EQUIPMENT;
            case REDSTONE -> CraftingBookCategory.REDSTONE;
            default -> CraftingBookCategory.MISC;
        };
    }
}
