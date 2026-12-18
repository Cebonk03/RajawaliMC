package net.minecraft.resources;

import java.util.function.Function;
import net.minecraft.core.HolderLookup;

// $VF: synthetic class
final class RegistryOps$HolderLookupAdapter$$Lambda implements Function {
   private RegistryOps$HolderLookupAdapter$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return RegistryOps.RegistryInfo.fromRegistryLookup((HolderLookup.RegistryLookup)var1);
   }
}
