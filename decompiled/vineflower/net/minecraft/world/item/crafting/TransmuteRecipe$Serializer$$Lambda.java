package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function5;

// $VF: synthetic class
final class TransmuteRecipe$Serializer$$Lambda implements Function5 {
   private TransmuteRecipe$Serializer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new TransmuteRecipe((String)var1, (CraftingBookCategory)var2, (Ingredient)var3, (Ingredient)var4, (TransmuteResult)var5);
   }
}
