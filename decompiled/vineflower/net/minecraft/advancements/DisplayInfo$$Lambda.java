package net.minecraft.advancements;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

// $VF: synthetic class
final class DisplayInfo$$Lambda implements StreamDecoder {
   private DisplayInfo$$Lambda() {
   }

   @Override
   public Object decode(Object var1) {
      return DisplayInfo.fromNetwork((RegistryFriendlyByteBuf)var1);
   }
}
