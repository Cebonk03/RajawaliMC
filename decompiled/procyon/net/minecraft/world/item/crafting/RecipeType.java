// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

public interface RecipeType<T extends Recipe<?>>
{
    public static final RecipeType<CraftingRecipe> CRAFTING = register("crafting");
    public static final RecipeType<SmeltingRecipe> SMELTING = register("smelting");
    public static final RecipeType<BlastingRecipe> BLASTING = register("blasting");
    public static final RecipeType<SmokingRecipe> SMOKING = register("smoking");
    public static final RecipeType<CampfireCookingRecipe> CAMPFIRE_COOKING = register("campfire_cooking");
    public static final RecipeType<StonecutterRecipe> STONECUTTING = register("stonecutting");
    public static final RecipeType<SmithingRecipe> SMITHING = register("smithing");
    
    default <T extends Recipe<?>> RecipeType<T> register(final String identifier) {
        return Registry.register(BuiltInRegistries.RECIPE_TYPE, Identifier.withDefaultNamespace(identifier), new RecipeType<T>() {
            @Override
            public String toString() {
                return identifier;
            }
        });
    }
}
