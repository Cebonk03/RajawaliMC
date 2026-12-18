package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class IntProviderType$$Lambda implements IntProviderType {
   private final MapCodec arg$1;

   private IntProviderType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return IntProviderType.lambda$register$0(this.arg$1);
   }
}
