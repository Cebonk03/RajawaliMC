package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class SingleItemRecipe$Serializer$$Lambda implements Function3 {
   private final SingleItemRecipe.Factory arg$1;

   private SingleItemRecipe$Serializer$$Lambda(SingleItemRecipe.Factory var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return this.arg$1.create((String)var1, (Ingredient)var2, (ItemStack)var3);
   }
}
