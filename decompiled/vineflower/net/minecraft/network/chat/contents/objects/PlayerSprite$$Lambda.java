package net.minecraft.network.chat.contents.objects;

import java.util.function.BiFunction;
import net.minecraft.world.item.component.ResolvableProfile;

// $VF: synthetic class
final class PlayerSprite$$Lambda implements BiFunction {
   private PlayerSprite$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PlayerSprite((ResolvableProfile)var1, (Boolean)var2);
   }
}
