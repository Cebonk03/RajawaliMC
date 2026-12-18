package net.minecraft.network.chat.numbers;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// $VF: synthetic class
final class NumberFormatTypes$$Lambda implements StreamCodec.CodecOperation {
   private NumberFormatTypes$$Lambda() {
   }

   @Override
   public StreamCodec apply(StreamCodec var1) {
      return ByteBufCodecs.optional(var1);
   }
}
