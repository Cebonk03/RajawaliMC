package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function5;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;

// $VF: synthetic class
final class SpringConfiguration$$Lambda implements Function5 {
   private SpringConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new SpringConfiguration((FluidState)var1, (Boolean)var2, (Integer)var3, (Integer)var4, (HolderSet<Block>)var5);
   }
}
