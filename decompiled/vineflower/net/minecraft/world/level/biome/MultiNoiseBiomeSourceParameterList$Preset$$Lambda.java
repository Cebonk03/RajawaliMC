package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import java.util.function.Function;

// $VF: synthetic class
final class MultiNoiseBiomeSourceParameterList$Preset$$Lambda implements Consumer {
   private final ImmutableList.Builder arg$1;
   private final Function arg$2;

   private MultiNoiseBiomeSourceParameterList$Preset$$Lambda(ImmutableList.Builder var1, Function var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      MultiNoiseBiomeSourceParameterList.Preset.lambda$generateOverworldBiomes$5(this.arg$1, this.arg$2, (Pair)var1);
   }
}
