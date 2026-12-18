// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import net.minecraft.advancements.Criterion;
import java.util.Map;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderGetter;

public class ShapelessRecipeBuilder implements RecipeBuilder
{
    private final HolderGetter<Item> items;
    private final RecipeCategory category;
    private final ItemStack result;
    private final List<Ingredient> ingredients;
    private final Map<String, Criterion<?>> criteria;
    private String group;
    
    private ShapelessRecipeBuilder(final HolderGetter<Item> items, final RecipeCategory category, final ItemStack result) {
        this.ingredients = new ArrayList<Ingredient>();
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.items = items;
        this.category = category;
        this.result = result;
    }
    
    public static ShapelessRecipeBuilder shapeless(final HolderGetter<Item> items, final RecipeCategory category, final ItemStack result) {
        return new ShapelessRecipeBuilder(items, category, result);
    }
    
    public static ShapelessRecipeBuilder shapeless(final HolderGetter<Item> items, final RecipeCategory category, final ItemLike result) {
        return shapeless(items, category, result, 1);
    }
    
    public static ShapelessRecipeBuilder shapeless(final HolderGetter<Item> items, final RecipeCategory category, final ItemLike result, final int count) {
        return new ShapelessRecipeBuilder(items, category, result.asItem().getDefaultInstance().copyWithCount(count));
    }
    
    public ShapelessRecipeBuilder requires(final TagKey<Item> tag) {
        return this.requires(Ingredient.of(this.items.getOrThrow(tag)));
    }
    
    public ShapelessRecipeBuilder requires(final ItemLike item) {
        return this.requires(item, 1);
    }
    
    public ShapelessRecipeBuilder requires(final ItemLike item, final int quantity) {
        for (int i = 0; i < quantity; ++i) {
            this.requires(Ingredient.of(item));
        }
        return this;
    }
    
    public ShapelessRecipeBuilder requires(final Ingredient ingredient) {
        return this.requires(ingredient, 1);
    }
    
    public ShapelessRecipeBuilder requires(final Ingredient ingredient, final int quantity) {
        for (int i = 0; i < quantity; ++i) {
            this.ingredients.add(ingredient);
        }
        return this;
    }
    
    @Override
    public ShapelessRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }
    
    @Override
    public ShapelessRecipeBuilder group(final String groupName) {
        this.group = groupName;
        return this;
    }
    
    @Override
    public Item getResult() {
        return this.result.getItem();
    }
    
    @Override
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final ShapelessRecipe shapelessRecipe = new ShapelessRecipe(Objects.requireNonNullElse(this.group, ""), RecipeBuilder.determineBookCategory(this.category), this.result, this.ingredients);
        output.accept(resourceKey, shapelessRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private void ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
    }
}
