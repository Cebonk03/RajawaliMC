package net.minecraft.world.flag;

import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class FeatureFlagRegistry$$Lambda implements Consumer {
   private final Set arg$1;

   private FeatureFlagRegistry$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.add((Identifier)var1);
   }
}
