package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

// $VF: synthetic class
final class RandomPatchConfiguration$$Lambda implements Function4 {
   private RandomPatchConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new RandomPatchConfiguration((Integer)var1, (Integer)var2, (Integer)var3, (Holder<PlacedFeature>)var4);
   }
}
