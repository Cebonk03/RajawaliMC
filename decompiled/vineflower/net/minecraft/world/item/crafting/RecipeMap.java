package net.minecraft.world.item.crafting;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class RecipeMap {
   public static final RecipeMap EMPTY = new RecipeMap(ImmutableMultimap.of(), Map.of());
   public final Multimap<RecipeType<?>, RecipeHolder<?>> byType;
   public final Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey;

   private RecipeMap(Multimap<RecipeType<?>, RecipeHolder<?>> byType, Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey) {
      this.byType = byType;
      this.byKey = byKey;
   }

   public static RecipeMap create(Iterable<RecipeHolder<?>> recipes) {
      ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> builder = ImmutableMultimap.builder();
      ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> builder1 = ImmutableMap.builder();

      for (RecipeHolder<?> recipeHolder : recipes) {
         builder.put(recipeHolder.value().getType(), recipeHolder);
         builder1.put(recipeHolder.id(), recipeHolder);
      }

      return new RecipeMap(LinkedHashMultimap.create(builder.build()), Maps.newLinkedHashMap(builder1.build()));
   }

   public void addRecipe(RecipeHolder<?> holder) {
      Collection<RecipeHolder<?>> recipes = this.byType.get(holder.value().getType());
      if (this.byKey.containsKey(holder.id())) {
         throw new IllegalStateException("Duplicate recipe ignored with ID " + holder.id());
      }

      recipes.add(holder);
      this.byKey.put(holder.id(), holder);
   }

   public <T extends RecipeInput> boolean removeRecipe(ResourceKey<Recipe<T>> mcKey) {
      RecipeHolder<Recipe<T>> remove = (RecipeHolder<Recipe<T>>)this.byKey.remove(mcKey);
      if (remove == null) {
         return false;
      }

      Collection<? extends RecipeHolder<? extends Recipe<T>>> recipes = this.byType(remove.value().getType());
      return recipes.remove(remove);
   }

   public <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
      return (Collection<RecipeHolder<T>>)this.byType.get(type);
   }

   public Collection<RecipeHolder<?>> values() {
      return this.byKey.values();
   }

   public @Nullable RecipeHolder<?> byKey(ResourceKey<Recipe<?>> key) {
      return this.byKey.get(key);
   }

   public <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getRecipesFor(RecipeType<T> type, I input, Level level) {
      if (input.isEmpty()) {
         return Collections.emptyList();
      }

      List<RecipeHolder<T>> result = new ArrayList<>();

      for (RecipeHolder<T> recipeHolder : this.byType(type)) {
         if (recipeHolder.value().matches(input, level)) {
            result.add(recipeHolder);
         }
      }

      return result;
   }
}
