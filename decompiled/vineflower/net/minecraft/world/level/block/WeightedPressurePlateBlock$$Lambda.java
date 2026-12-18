package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

// $VF: synthetic class
final class WeightedPressurePlateBlock$$Lambda implements Function3 {
   private WeightedPressurePlateBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new WeightedPressurePlateBlock((Integer)var1, (BlockSetType)var2, (BlockBehaviour.Properties)var3);
   }
}
