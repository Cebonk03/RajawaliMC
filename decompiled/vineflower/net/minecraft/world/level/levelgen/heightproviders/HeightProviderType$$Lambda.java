package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class HeightProviderType$$Lambda implements HeightProviderType {
   private final MapCodec arg$1;

   private HeightProviderType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return HeightProviderType.lambda$register$0(this.arg$1);
   }
}
