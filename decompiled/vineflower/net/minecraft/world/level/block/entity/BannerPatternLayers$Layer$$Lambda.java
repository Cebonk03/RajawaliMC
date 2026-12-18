package net.minecraft.world.level.block.entity;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;

// $VF: synthetic class
final class BannerPatternLayers$Layer$$Lambda implements BiFunction {
   private BannerPatternLayers$Layer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BannerPatternLayers.Layer((Holder<BannerPattern>)var1, (DyeColor)var2);
   }
}
