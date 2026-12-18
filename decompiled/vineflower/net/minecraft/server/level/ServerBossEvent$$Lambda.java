package net.minecraft.server.level;

import java.util.function.Function;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.BossEvent;

// $VF: synthetic class
final class ServerBossEvent$$Lambda implements Function {
   private ServerBossEvent$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ClientboundBossEventPacket.createUpdatePropertiesPacket((BossEvent)var1);
   }
}
