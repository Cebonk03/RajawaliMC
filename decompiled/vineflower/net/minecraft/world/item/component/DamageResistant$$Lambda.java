package net.minecraft.world.item.component;

import java.util.function.Function;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

// $VF: synthetic class
final class DamageResistant$$Lambda implements Function {
   private DamageResistant$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new DamageResistant((TagKey<DamageType>)var1);
   }
}
