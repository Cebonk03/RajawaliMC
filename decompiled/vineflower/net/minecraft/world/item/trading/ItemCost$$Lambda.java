package net.minecraft.world.item.trading;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

// $VF: synthetic class
final class ItemCost$$Lambda implements StreamCodec.CodecOperation {
   private ItemCost$$Lambda() {
   }

   @Override
   public StreamCodec apply(StreamCodec var1) {
      return ByteBufCodecs.optional(var1);
   }
}
