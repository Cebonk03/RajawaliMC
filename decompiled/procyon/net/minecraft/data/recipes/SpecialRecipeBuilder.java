// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import java.util.function.Function;

public class SpecialRecipeBuilder
{
    private final Function<CraftingBookCategory, Recipe<?>> factory;
    
    public SpecialRecipeBuilder(final Function<CraftingBookCategory, Recipe<?>> factory) {
        this.factory = factory;
    }
    
    public static SpecialRecipeBuilder special(final Function<CraftingBookCategory, Recipe<?>> factory) {
        return new SpecialRecipeBuilder(factory);
    }
    
    public void save(final RecipeOutput recipeOutput, final String recipeId) {
        this.save(recipeOutput, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, Identifier.parse(recipeId)));
    }
    
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        output.accept(resourceKey, this.factory.apply(CraftingBookCategory.MISC), null);
    }
}
