package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.trim.TrimPattern;

// $VF: synthetic class
final class SmithingTrimRecipe$Serializer$$Lambda implements Function4 {
   private SmithingTrimRecipe$Serializer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SmithingTrimRecipe((Ingredient)var1, (Ingredient)var2, (Ingredient)var3, (Holder<TrimPattern>)var4);
   }
}
