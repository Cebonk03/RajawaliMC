package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

// $VF: synthetic class
final class MapDecorations$Entry$$Lambda implements Function4 {
   private MapDecorations$Entry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new MapDecorations.Entry((Holder<MapDecorationType>)var1, (Double)var2, (Double)var3, (Float)var4);
   }
}
