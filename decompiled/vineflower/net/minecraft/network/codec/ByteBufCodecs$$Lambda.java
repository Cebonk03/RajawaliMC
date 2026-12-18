package net.minecraft.network.codec;

import java.util.function.Supplier;
import net.minecraft.nbt.NbtAccounter;

// $VF: synthetic class
final class ByteBufCodecs$$Lambda implements Supplier {
   private ByteBufCodecs$$Lambda() {
   }

   @Override
   public Object get() {
      return NbtAccounter.unlimitedHeap();
   }
}
