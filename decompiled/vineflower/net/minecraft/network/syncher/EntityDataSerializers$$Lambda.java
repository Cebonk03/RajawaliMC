package net.minecraft.network.syncher;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// $VF: synthetic class
final class EntityDataSerializers$$Lambda implements StreamCodec.CodecOperation {
   private EntityDataSerializers$$Lambda() {
   }

   @Override
   public StreamCodec apply(StreamCodec var1) {
      return ByteBufCodecs.optional(var1);
   }
}
