package net.minecraft.world.item.crafting;

import java.util.function.Function;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class TransmuteResult$$Lambda implements Function {
   private final TransmuteResult arg$1;

   private TransmuteResult$$Lambda(TransmuteResult var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return TransmuteResult.lambda$validate$2(this.arg$1, (ItemStack)var1);
   }
}
