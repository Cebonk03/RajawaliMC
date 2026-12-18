package net.minecraft.world.entity.ai.attributes;

import java.util.function.Consumer;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class AttributeSupplier$Builder$$Lambda implements Consumer {
   private final AttributeSupplier.Builder arg$1;
   private final Holder arg$2;

   private AttributeSupplier$Builder$$Lambda(AttributeSupplier.Builder var1, Holder var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$create$0(this.arg$2, (AttributeInstance)var1);
   }
}
