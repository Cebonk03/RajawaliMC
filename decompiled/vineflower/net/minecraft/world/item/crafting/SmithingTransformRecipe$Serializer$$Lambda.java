package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;

// $VF: synthetic class
final class SmithingTransformRecipe$Serializer$$Lambda implements Function4 {
   private SmithingTransformRecipe$Serializer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SmithingTransformRecipe((Optional<Ingredient>)var1, (Ingredient)var2, (Optional<Ingredient>)var3, (TransmuteResult)var4);
   }
}
