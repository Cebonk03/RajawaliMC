// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.TransmuteResult;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.LinkedHashMap;
import net.minecraft.advancements.Criterion;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

public class SmithingTransformRecipeBuilder
{
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final RecipeCategory category;
    private final Item result;
    private final Map<String, Criterion<?>> criteria;
    
    public SmithingTransformRecipeBuilder(final Ingredient template, final Ingredient base, final Ingredient addition, final RecipeCategory category, final Item result) {
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.category = category;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }
    
    public static SmithingTransformRecipeBuilder smithing(final Ingredient template, final Ingredient base, final Ingredient addition, final RecipeCategory category, final Item result) {
        return new SmithingTransformRecipeBuilder(template, base, addition, category, result);
    }
    
    public SmithingTransformRecipeBuilder unlocks(final String key, final Criterion<?> criterion) {
        this.criteria.put(key, criterion);
        return this;
    }
    
    public void save(final RecipeOutput recipeOutput, final String recipeId) {
        this.save(recipeOutput, ResourceKey.create((ResourceKey<? extends Registry<Recipe<?>>>)Registries.RECIPE, Identifier.parse(recipeId)));
    }
    
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final SmithingTransformRecipe smithingTransformRecipe = new SmithingTransformRecipe(Optional.of(this.template), this.base, Optional.of(this.addition), new TransmuteResult(this.result));
        output.accept(resourceKey, smithingTransformRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
