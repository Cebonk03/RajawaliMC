// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class RecipeBookCategories
{
    public static final RecipeBookCategory CRAFTING_BUILDING_BLOCKS;
    public static final RecipeBookCategory CRAFTING_REDSTONE;
    public static final RecipeBookCategory CRAFTING_EQUIPMENT;
    public static final RecipeBookCategory CRAFTING_MISC;
    public static final RecipeBookCategory FURNACE_FOOD;
    public static final RecipeBookCategory FURNACE_BLOCKS;
    public static final RecipeBookCategory FURNACE_MISC;
    public static final RecipeBookCategory BLAST_FURNACE_BLOCKS;
    public static final RecipeBookCategory BLAST_FURNACE_MISC;
    public static final RecipeBookCategory SMOKER_FOOD;
    public static final RecipeBookCategory STONECUTTER;
    public static final RecipeBookCategory SMITHING;
    public static final RecipeBookCategory CAMPFIRE;
    
    private static RecipeBookCategory register(final String name) {
        return Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, name, new RecipeBookCategory());
    }
    
    public static RecipeBookCategory bootstrap(final Registry<RecipeBookCategory> registry) {
        return RecipeBookCategories.CAMPFIRE;
    }
    
    static {
        CRAFTING_BUILDING_BLOCKS = register("crafting_building_blocks");
        CRAFTING_REDSTONE = register("crafting_redstone");
        CRAFTING_EQUIPMENT = register("crafting_equipment");
        CRAFTING_MISC = register("crafting_misc");
        FURNACE_FOOD = register("furnace_food");
        FURNACE_BLOCKS = register("furnace_blocks");
        FURNACE_MISC = register("furnace_misc");
        BLAST_FURNACE_BLOCKS = register("blast_furnace_blocks");
        BLAST_FURNACE_MISC = register("blast_furnace_misc");
        SMOKER_FOOD = register("smoker_food");
        STONECUTTER = register("stonecutter");
        SMITHING = register("smithing");
        CAMPFIRE = register("campfire");
    }
}
