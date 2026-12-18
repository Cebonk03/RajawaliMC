// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import java.util.Objects;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import java.util.LinkedHashMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Lists;
import net.minecraft.world.level.ItemLike;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.Map;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderGetter;

public class ShapedRecipeBuilder implements RecipeBuilder
{
    private final HolderGetter<Item> items;
    private final RecipeCategory category;
    private final Item result;
    private final int count;
    private final List<String> rows;
    private final Map<Character, Ingredient> key;
    private final Map<String, Criterion<?>> criteria;
    private String group;
    private boolean showNotification;
    
    private ShapedRecipeBuilder(final HolderGetter<Item> items, final RecipeCategory category, final ItemLike result, final int count) {
        this.rows = (List<String>)Lists.newArrayList();
        this.key = (Map<Character, Ingredient>)Maps.newLinkedHashMap();
        this.criteria = new LinkedHashMap<String, Criterion<?>>();
        this.showNotification = true;
        this.items = items;
        this.category = category;
        this.result = result.asItem();
        this.count = count;
    }
    
    public static ShapedRecipeBuilder shaped(final HolderGetter<Item> items, final RecipeCategory category, final ItemLike result) {
        return shaped(items, category, result, 1);
    }
    
    public static ShapedRecipeBuilder shaped(final HolderGetter<Item> items, final RecipeCategory category, final ItemLike result, final int count) {
        return new ShapedRecipeBuilder(items, category, result, count);
    }
    
    public ShapedRecipeBuilder define(final Character symbol, final TagKey<Item> tag) {
        return this.define(symbol, Ingredient.of(this.items.getOrThrow(tag)));
    }
    
    public ShapedRecipeBuilder define(final Character symbol, final ItemLike item) {
        return this.define(symbol, Ingredient.of(item));
    }
    
    public ShapedRecipeBuilder define(final Character symbol, final Ingredient ingredient) {
        if (this.key.containsKey(symbol)) {
            throw new IllegalArgumentException("Symbol '" + symbol + "' is already defined!");
        }
        if (symbol == ' ') {
            throw new IllegalArgumentException("Symbol ' ' (whitespace) is reserved and cannot be defined");
        }
        this.key.put(symbol, ingredient);
        return this;
    }
    
    public ShapedRecipeBuilder pattern(final String pattern) {
        if (!this.rows.isEmpty() && pattern.length() != this.rows.get(0).length()) {
            throw new IllegalArgumentException("Pattern must be the same width on every line!");
        }
        this.rows.add(pattern);
        return this;
    }
    
    @Override
    public ShapedRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }
    
    @Override
    public ShapedRecipeBuilder group(final String groupName) {
        this.group = groupName;
        return this;
    }
    
    public ShapedRecipeBuilder showNotification(final boolean showNotification) {
        this.showNotification = showNotification;
        return this;
    }
    
    @Override
    public Item getResult() {
        return this.result;
    }
    
    @Override
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> resourceKey) {
        final ShapedRecipePattern shapedRecipePattern = this.ensureValid(resourceKey);
        final Advancement.Builder builder = output.advancement().addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceKey)).rewards(AdvancementRewards.Builder.recipe(resourceKey)).requirements(AdvancementRequirements.Strategy.OR);
        final Map<String, Criterion<?>> criteria = this.criteria;
        final Advancement.Builder obj = builder;
        Objects.requireNonNull(obj);
        criteria.forEach(obj::addCriterion);
        final ShapedRecipe shapedRecipe = new ShapedRecipe(Objects.requireNonNullElse(this.group, ""), RecipeBuilder.determineBookCategory(this.category), shapedRecipePattern, new ItemStack(this.result, this.count), this.showNotification);
        output.accept(resourceKey, shapedRecipe, builder.build(resourceKey.identifier().withPrefix("recipes/" + this.category.getFolderName())));
    }
    
    private ShapedRecipePattern ensureValid(final ResourceKey<Recipe<?>> recipe) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + String.valueOf(recipe.identifier()));
        }
        return ShapedRecipePattern.of(this.key, this.rows);
    }
}
