package net.minecraft.server;

import java.util.function.Consumer;
import net.minecraft.core.Registry;

// $VF: synthetic class
final class ReloadableServerResources$$Lambda implements Consumer {
   private ReloadableServerResources$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ((Registry.PendingTags)var1).apply();
   }
}
