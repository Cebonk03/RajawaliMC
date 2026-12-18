package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

// $VF: synthetic class
final class MushroomBlock$$Lambda implements BiFunction {
   private MushroomBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MushroomBlock((ResourceKey<ConfiguredFeature<?, ?>>)var1, (BlockBehaviour.Properties)var2);
   }
}
