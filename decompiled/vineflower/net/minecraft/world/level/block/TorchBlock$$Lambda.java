package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class TorchBlock$$Lambda implements BiFunction {
   private TorchBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TorchBlock((SimpleParticleType)var1, (BlockBehaviour.Properties)var2);
   }
}
