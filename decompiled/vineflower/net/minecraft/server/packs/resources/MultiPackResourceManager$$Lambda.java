package net.minecraft.server.packs.resources;

import java.util.function.Consumer;
import net.minecraft.server.packs.PackResources;

// $VF: synthetic class
final class MultiPackResourceManager$$Lambda implements Consumer {
   private MultiPackResourceManager$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ((PackResources)var1).close();
   }
}
