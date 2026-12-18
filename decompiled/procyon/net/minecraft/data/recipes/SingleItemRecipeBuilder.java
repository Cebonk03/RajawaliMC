// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import java.util.LinkedHashMap;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.advancements.Criterion;
import java.util.Map;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Item;

public class SingleItemRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final Item result;
    private final Ingredient ingredient;
    private final int count;
    private final Map<String, Criterion<?>> criteria;
    private String group;
    private final SingleItemRecipe.Factory<?> factory;
    
    public SingleItemRecipeBuilder(final RecipeCategory category, final SingleItemRecipe.Factory<?> factory, final Ingredient ingredient, final ItemLike result, final int count) {
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.category = category;
        this.factory = factory;
        this.result = result.asItem();
        this.ingredient = ingredient;
        this.count = count;
    }
    
    public static SingleItemRecipeBuilder stonecutting(final Ingredient ingredient, final RecipeCategory category, final ItemLike result) {
        return new SingleItemRecipeBuilder(category, StonecutterRecipe::new, ingredient, result, 1);
    }
    
    public static SingleItemRecipeBuilder stonecutting(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final int count) {
        return new SingleItemRecipeBuilder(category, StonecutterRecipe::new, ingredient, result, count);
    }
    
    @Override
    public SingleItemRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }
    
    @Override
    public SingleItemRecipeBuilder group(final String groupName) {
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
        final SingleItemRecipe singleItemRecipe = (SingleItemRecipe)this.factory.create(Objects.requireNonNullElse(this.group, ""), this.ingredient, new ItemStack(this.result, this.count));
        output.accept(resourceKey, singleItemRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
