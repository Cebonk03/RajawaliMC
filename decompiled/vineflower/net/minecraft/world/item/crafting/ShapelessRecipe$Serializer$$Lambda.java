package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class ShapelessRecipe$Serializer$$Lambda implements Function4 {
   private ShapelessRecipe$Serializer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new ShapelessRecipe((String)var1, (CraftingBookCategory)var2, (ItemStack)var3, (List<Ingredient>)var4);
   }
}
