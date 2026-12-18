package net.minecraft.util.debug;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

// $VF: synthetic class
final class DebugBrainDump$$Lambda implements StreamDecoder {
   private DebugBrainDump$$Lambda() {
   }

   @Override
   public Object decode(Object var1) {
      return new DebugBrainDump((FriendlyByteBuf)var1);
   }
}
