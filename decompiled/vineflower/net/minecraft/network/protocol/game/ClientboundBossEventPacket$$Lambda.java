package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

// $VF: synthetic class
final class ClientboundBossEventPacket$$Lambda implements StreamDecoder {
   private ClientboundBossEventPacket$$Lambda() {
   }

   @Override
   public Object decode(Object var1) {
      return new ClientboundBossEventPacket((RegistryFriendlyByteBuf)var1);
   }
}
