package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

// $VF: synthetic class
final class RecipeCraftedTrigger$TriggerInstance$$Lambda implements Function3 {
   private RecipeCraftedTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new RecipeCraftedTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (ResourceKey<Recipe<?>>)var2, (List<ItemPredicate>)var3);
   }
}
