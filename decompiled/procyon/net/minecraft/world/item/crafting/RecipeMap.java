// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.Level;
import java.util.Collection;
import java.util.Iterator;
import com.google.common.collect.Maps;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import com.google.common.collect.Multimap;

public class RecipeMap
{
    public static final RecipeMap EMPTY;
    public final Multimap<RecipeType<?>, RecipeHolder<?>> byType;
    public final Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey;
    
    private RecipeMap(final Multimap<RecipeType<?>, RecipeHolder<?>> byType, final Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey) {
        this.byType = byType;
        this.byKey = byKey;
    }
    
    public static RecipeMap create(final Iterable<RecipeHolder<?>> recipes) {
        final ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> builder = ImmutableMultimap.builder();
        final ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> builder2 = ImmutableMap.builder();
        for (final RecipeHolder<?> recipeHolder : recipes) {
            builder.put(((Recipe<RecipeInput>)recipeHolder.value()).getType(), recipeHolder);
            builder2.put(recipeHolder.id(), recipeHolder);
        }
        return new RecipeMap((Multimap<RecipeType<?>, RecipeHolder<?>>)LinkedHashMultimap.create((Multimap<?, ?>)builder.build()), (Map<ResourceKey<Recipe<?>>, RecipeHolder<?>>)Maps.newLinkedHashMap((Map<?, ?>)builder2.build()));
    }
    
    public void addRecipe(final RecipeHolder<?> holder) {
        final Collection<RecipeHolder<?>> recipes = this.byType.get(((Recipe<RecipeInput>)holder.value()).getType());
        if (this.byKey.containsKey(holder.id())) {
            throw new IllegalStateException("Duplicate recipe ignored with ID " + String.valueOf(holder.id()));
        }
        recipes.add(holder);
        this.byKey.put(holder.id(), holder);
    }
    
    public <T extends RecipeInput> boolean removeRecipe(final ResourceKey<Recipe<T>> mcKey) {
        final RecipeHolder<Recipe<T>> remove = this.byKey.remove(mcKey);
        if (remove == null) {
            return false;
        }
        final Collection<? extends RecipeHolder<? extends Recipe<T>>> recipes = this.byType(remove.value().getType());
        return recipes.remove(remove);
    }
    
    public <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(final RecipeType<T> type) {
        return (Collection<RecipeHolder<T>>)this.byType.get(type);
    }
    
    public Collection<RecipeHolder<?>> values() {
        return this.byKey.values();
    }
    
    public RecipeHolder<?> byKey(final ResourceKey<Recipe<?>> key) {
        return this.byKey.get(key);
    }
    
    public <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getRecipesFor(final RecipeType<T> type, final I input, final Level level) {
        if (input.isEmpty()) {
            return Collections.emptyList();
        }
        final List<RecipeHolder<T>> result = new ArrayList<RecipeHolder<T>>();
        for (final RecipeHolder<T> recipeHolder : this.byType(type)) {
            if (recipeHolder.value().matches(input, level)) {
                result.add(recipeHolder);
            }
        }
        return result;
    }
    
    static {
        EMPTY = new RecipeMap((Multimap<RecipeType<?>, RecipeHolder<?>>)ImmutableMultimap.of(), Map.of());
    }
}
