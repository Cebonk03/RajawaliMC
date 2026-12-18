package net.minecraft.world.item.crafting.display;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;

// $VF: synthetic class
final class RecipeDisplayEntry$$Lambda implements Function5 {
   private RecipeDisplayEntry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new RecipeDisplayEntry((RecipeDisplayId)var1, (RecipeDisplay)var2, (OptionalInt)var3, (RecipeBookCategory)var4, (Optional<List<Ingredient>>)var5);
   }
}
