// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.item.crafting.TransmuteResult;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;

public class TransmuteRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final Holder<Item> result;
    private final Ingredient input;
    private final Ingredient material;
    private final Map<String, Criterion<?>> criteria;
    private String group;
    
    private TransmuteRecipeBuilder(final RecipeCategory category, final Holder<Item> result, final Ingredient input, final Ingredient material) {
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.category = category;
        this.result = result;
        this.input = input;
        this.material = material;
    }
    
    public static TransmuteRecipeBuilder transmute(final RecipeCategory category, final Ingredient input, final Ingredient material, final Item result) {
        return new TransmuteRecipeBuilder(category, result.builtInRegistryHolder(), input, material);
    }
    
    @Override
    public TransmuteRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }
    
    @Override
    public TransmuteRecipeBuilder group(final String groupName) {
        this.group = groupName;
        return this;
    }
    
    @Override
    public Item getResult() {
        return this.result.value();
    }
    
    @Override
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final TransmuteRecipe transmuteRecipe = new TransmuteRecipe(Objects.requireNonNullElse(this.group, ""), RecipeBuilder.determineBookCategory(this.category), this.input, this.material, new TransmuteResult(this.result.value()));
        output.accept(resourceKey, transmuteRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
