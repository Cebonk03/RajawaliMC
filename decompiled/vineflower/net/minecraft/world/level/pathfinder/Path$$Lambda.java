package net.minecraft.world.level.pathfinder;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamDecoder;

// $VF: synthetic class
final class Path$$Lambda implements StreamDecoder {
   private Path$$Lambda() {
   }

   @Override
   public Object decode(Object var1) {
      return Path.createFromStream((FriendlyByteBuf)var1);
   }
}
