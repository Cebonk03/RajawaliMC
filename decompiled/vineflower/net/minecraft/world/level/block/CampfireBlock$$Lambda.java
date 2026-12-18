package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class CampfireBlock$$Lambda implements Function3 {
   private CampfireBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CampfireBlock((Boolean)var1, (Integer)var2, (BlockBehaviour.Properties)var3);
   }
}
