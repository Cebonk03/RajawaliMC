package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.util.Function6;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

// $VF: synthetic class
final class HugeFungusConfiguration$$Lambda implements Function6 {
   private HugeFungusConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new HugeFungusConfiguration((BlockState)var1, (BlockState)var2, (BlockState)var3, (BlockState)var4, (BlockPredicate)var5, (Boolean)var6);
   }
}
