// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import java.util.LinkedHashMap;
import net.minecraft.advancements.Criterion;
import java.util.Map;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Ingredient;

public class SmithingTrimRecipeBuilder
{
    private final RecipeCategory category;
    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final Holder<TrimPattern> pattern;
    private final Map<String, Criterion<?>> criteria;
    
    public SmithingTrimRecipeBuilder(final RecipeCategory category, final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern) {
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.category = category;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.pattern = pattern;
    }
    
    public static SmithingTrimRecipeBuilder smithingTrim(final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern, final RecipeCategory category) {
        return new SmithingTrimRecipeBuilder(category, template, base, addition, pattern);
    }
    
    public SmithingTrimRecipeBuilder unlocks(final String key, final Criterion<?> criterion) {
        this.criteria.put(key, criterion);
        return this;
    }
    
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final SmithingTrimRecipe smithingTrimRecipe = new SmithingTrimRecipe(this.template, this.base, this.addition, this.pattern);
        output.accept(resourceKey, smithingTrimRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
