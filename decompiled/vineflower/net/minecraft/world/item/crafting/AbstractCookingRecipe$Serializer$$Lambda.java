package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function6;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class AbstractCookingRecipe$Serializer$$Lambda implements Function6 {
   private final AbstractCookingRecipe.Factory arg$1;

   private AbstractCookingRecipe$Serializer$$Lambda(AbstractCookingRecipe.Factory var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return this.arg$1.create((String)var1, (CookingBookCategory)var2, (Ingredient)var3, (ItemStack)var4, (Float)var5, (Integer)var6);
   }
}
