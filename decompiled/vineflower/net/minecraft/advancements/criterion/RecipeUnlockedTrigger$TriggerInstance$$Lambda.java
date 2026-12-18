package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

// $VF: synthetic class
final class RecipeUnlockedTrigger$TriggerInstance$$Lambda implements BiFunction {
   private RecipeUnlockedTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RecipeUnlockedTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (ResourceKey<Recipe<?>>)var2);
   }
}
