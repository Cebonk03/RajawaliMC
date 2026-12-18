package net.minecraft.server.packs.repository;

import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class PackSource$$Lambda implements UnaryOperator {
   private final Component arg$1;

   private PackSource$$Lambda(Component var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PackSource.lambda$decorateWithSource$0(this.arg$1, (Component)var1);
   }
}
