package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

// $VF: synthetic class
final class FungusBlock$$Lambda implements Function3 {
   private FungusBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new FungusBlock((ResourceKey<ConfiguredFeature<?, ?>>)var1, (Block)var2, (BlockBehaviour.Properties)var3);
   }
}
