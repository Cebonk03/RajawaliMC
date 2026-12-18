package net.minecraft.network.chat.contents.objects;

import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class AtlasSprite$$Lambda implements BiFunction {
   private AtlasSprite$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new AtlasSprite((Identifier)var1, (Identifier)var2);
   }
}
