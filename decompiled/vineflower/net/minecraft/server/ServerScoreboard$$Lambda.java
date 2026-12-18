package net.minecraft.server;

import java.util.function.Consumer;
import net.minecraft.world.scores.PlayerTeam;

// $VF: synthetic class
final class ServerScoreboard$$Lambda implements Consumer {
   private final ServerScoreboard arg$1;

   private ServerScoreboard$$Lambda(ServerScoreboard var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$load$3((PlayerTeam.Packed)var1);
   }
}
