package net.minecraft.server.level;

import java.util.function.Consumer;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;

// $VF: synthetic class
final class ServerLevel$$Lambda implements Consumer {
   private final ServerLevel arg$1;
   private final TickRateManager arg$2;

   private ServerLevel$$Lambda(ServerLevel var1, TickRateManager var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$tick$4(this.arg$2, (Entity)var1);
   }
}
