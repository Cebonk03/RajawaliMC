package io.papermc.paper.registry;

import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class PaperRegistryListenerManager$$Lambda implements PaperRegistryListenerManager.RegisterMethod {
   private PaperRegistryListenerManager$$Lambda() {
   }

   @Override
   public Object register(WritableRegistry var1, ResourceKey var2, Object var3, RegistrationInfo var4) {
      return var1.register(var2, var3, var4);
   }
}
