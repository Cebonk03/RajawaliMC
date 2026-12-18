package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

// $VF: synthetic class
final class CarverConfiguration$$Lambda implements Function6 {
   private CarverConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new CarverConfiguration(
         (Float)var1, (HeightProvider)var2, (FloatProvider)var3, (VerticalAnchor)var4, (CarverDebugSettings)var5, (HolderSet<Block>)var6
      );
   }
}
