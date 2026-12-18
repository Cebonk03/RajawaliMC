package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class BedRule$$Lambda implements Function4 {
   private BedRule$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BedRule((BedRule.Rule)var1, (BedRule.Rule)var2, (Boolean)var3, (Optional<Component>)var4);
   }
}
