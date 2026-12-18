package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class ReplaceSphereConfiguration$$Lambda implements Function3 {
   private ReplaceSphereConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ReplaceSphereConfiguration((BlockState)var1, (BlockState)var2, (IntProvider)var3);
   }
}
