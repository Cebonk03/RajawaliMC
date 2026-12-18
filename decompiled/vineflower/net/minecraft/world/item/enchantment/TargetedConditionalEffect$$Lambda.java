package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class TargetedConditionalEffect$$Lambda implements Function3 {
   private TargetedConditionalEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return TargetedConditionalEffect.lambda$equipmentDropsCodec$3((EnchantmentTarget)var1, var2, (Optional)var3);
   }
}
