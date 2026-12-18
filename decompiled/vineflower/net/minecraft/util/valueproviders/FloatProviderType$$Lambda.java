package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class FloatProviderType$$Lambda implements FloatProviderType {
   private final MapCodec arg$1;

   private FloatProviderType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return FloatProviderType.lambda$register$0(this.arg$1);
   }
}
