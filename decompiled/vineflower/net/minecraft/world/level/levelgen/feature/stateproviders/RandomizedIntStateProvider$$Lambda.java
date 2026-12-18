package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.IntProvider;

// $VF: synthetic class
final class RandomizedIntStateProvider$$Lambda implements Function3 {
   private RandomizedIntStateProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new RandomizedIntStateProvider((BlockStateProvider)var1, (String)var2, (IntProvider)var3);
   }
}
