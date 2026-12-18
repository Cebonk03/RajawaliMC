package net.minecraft.server.packs.resources;

import java.nio.file.Path;

// $VF: synthetic class
final class IoSupplier$$Lambda implements IoSupplier {
   private final Path arg$1;

   private IoSupplier$$Lambda(Path var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return IoSupplier.lambda$create$0(this.arg$1);
   }
}
