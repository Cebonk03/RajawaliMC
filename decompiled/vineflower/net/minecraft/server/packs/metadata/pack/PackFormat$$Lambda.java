package net.minecraft.server.packs.metadata.pack;

import java.util.function.Function;
import net.minecraft.util.InclusiveRange;

// $VF: synthetic class
final class PackFormat$$Lambda implements Function {
   private final int arg$1;

   private PackFormat$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PackFormat.lambda$packCodec$3(this.arg$1, (InclusiveRange)var1);
   }
}
