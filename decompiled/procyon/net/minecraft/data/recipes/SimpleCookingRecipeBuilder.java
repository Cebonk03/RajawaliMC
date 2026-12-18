// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import java.util.LinkedHashMap;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.advancements.Criterion;
import java.util.Map;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CookingBookCategory;

public class SimpleCookingRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final CookingBookCategory bookCategory;
    private final Item result;
    private final Ingredient ingredient;
    private final float experience;
    private final int cookingTime;
    private final Map<String, Criterion<?>> criteria;
    private String group;
    private final AbstractCookingRecipe.Factory<?> factory;
    
    private SimpleCookingRecipeBuilder(final RecipeCategory category, final CookingBookCategory bookCategory, final ItemLike result, final Ingredient ingredient, final float experience, final int cookingTime, final AbstractCookingRecipe.Factory<?> factory) {
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.category = category;
        this.bookCategory = bookCategory;
        this.result = result.asItem();
        this.ingredient = ingredient;
        this.experience = experience;
        this.cookingTime = cookingTime;
        this.factory = factory;
    }
    
    public static <T extends AbstractCookingRecipe> SimpleCookingRecipeBuilder generic(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime, final RecipeSerializer<T> cookingSerializer, final AbstractCookingRecipe.Factory<T> factory) {
        return new SimpleCookingRecipeBuilder(category, determineRecipeCategory(cookingSerializer, result), result, ingredient, experience, cookingTime, factory);
    }
    
    public static SimpleCookingRecipeBuilder campfireCooking(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime) {
        return new SimpleCookingRecipeBuilder(category, CookingBookCategory.FOOD, result, ingredient, experience, cookingTime, CampfireCookingRecipe::new);
    }
    
    public static SimpleCookingRecipeBuilder blasting(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime) {
        return new SimpleCookingRecipeBuilder(category, determineBlastingRecipeCategory(result), result, ingredient, experience, cookingTime, BlastingRecipe::new);
    }
    
    public static SimpleCookingRecipeBuilder smelting(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime) {
        return new SimpleCookingRecipeBuilder(category, determineSmeltingRecipeCategory(result), result, ingredient, experience, cookingTime, SmeltingRecipe::new);
    }
    
    public static SimpleCookingRecipeBuilder smoking(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final float experience, final int cookingTime) {
        return new SimpleCookingRecipeBuilder(category, CookingBookCategory.FOOD, result, ingredient, experience, cookingTime, SmokingRecipe::new);
    }
    
    @Override
    public SimpleCookingRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }
    
    @Override
    public SimpleCookingRecipeBuilder group(final String groupName) {
        this.group = groupName;
        return this;
    }
    
    @Override
    public Item getResult() {
        return this.result;
    }
    
    @Override
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final AbstractCookingRecipe abstractCookingRecipe = (AbstractCookingRecipe)this.factory.create(Objects.requireNonNullElse(this.group, ""), this.bookCategory, this.ingredient, new ItemStack(this.result), this.experience, this.cookingTime);
        output.accept(resourceKey, abstractCookingRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private static CookingBookCategory determineSmeltingRecipeCategory(final ItemLike result) {
        if (result.asItem().components().has(DataComponents.FOOD)) {
            return CookingBookCategory.FOOD;
        }
        return (result.asItem() instanceof BlockItem) ? CookingBookCategory.BLOCKS : CookingBookCategory.MISC;
    }
    
    private static CookingBookCategory determineBlastingRecipeCategory(final ItemLike result) {
        return (result.asItem() instanceof BlockItem) ? CookingBookCategory.BLOCKS : CookingBookCategory.MISC;
    }
    
    private static CookingBookCategory determineRecipeCategory(final RecipeSerializer<? extends AbstractCookingRecipe> serializer, final ItemLike result) {
        if (serializer == RecipeSerializer.SMELTING_RECIPE) {
            return determineSmeltingRecipeCategory(result);
        }
        if (serializer == RecipeSerializer.BLASTING_RECIPE) {
            return determineBlastingRecipeCategory(result);
        }
        if (serializer != RecipeSerializer.SMOKING_RECIPE && serializer != RecipeSerializer.CAMPFIRE_COOKING_RECIPE) {
            throw new IllegalStateException("Unknown cooking recipe type");
        }
        return CookingBookCategory.FOOD;
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
