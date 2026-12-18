package io.papermc.paper.console;

import com.google.common.base.Supplier;
import net.minecraft.server.dedicated.DedicatedServer;

// $VF: synthetic class
final class BrigadierCommandCompleter$$Lambda implements Supplier {
   private final DedicatedServer arg$1;

   private BrigadierCommandCompleter$$Lambda(DedicatedServer var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.createCommandSourceStack();
   }
}
