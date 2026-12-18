package net.minecraft.server.players;

import java.util.function.Supplier;

// $VF: synthetic class
final class PlayerList$$Lambda implements Supplier {
   private final PlayerList arg$1;
   private final int arg$2;

   private PlayerList$$Lambda(PlayerList var1, int var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return this.arg$1.lambda$saveAll$8(this.arg$2);
   }
}
