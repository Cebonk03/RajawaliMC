package net.minecraft.network.syncher;

import net.minecraft.network.codec.StreamCodec;

// $VF: synthetic class
final class EntityDataSerializer$$Lambda implements EntityDataSerializer.ForValueType {
   private final StreamCodec arg$1;

   private EntityDataSerializer$$Lambda(StreamCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public StreamCodec codec() {
      return EntityDataSerializer.lambda$forValueType$0(this.arg$1);
   }
}
