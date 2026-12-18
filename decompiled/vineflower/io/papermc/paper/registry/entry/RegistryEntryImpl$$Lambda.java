package io.papermc.paper.registry.entry;

import java.util.function.Supplier;
import net.minecraft.core.Registry;

// $VF: synthetic class
final class RegistryEntryImpl$$Lambda implements Supplier {
   private final RegistryEntryImpl arg$1;
   private final Registry arg$2;

   private RegistryEntryImpl$$Lambda(RegistryEntryImpl var1, Registry var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$createRegistryHolder$0(this.arg$2);
   }
}
