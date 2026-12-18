package net.minecraft.network.protocol.game;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class ClientboundSetTimePacket$$Lambda implements Function3 {
   private ClientboundSetTimePacket$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ClientboundSetTimePacket((Long)var1, (Long)var2, (Boolean)var3);
   }
}
