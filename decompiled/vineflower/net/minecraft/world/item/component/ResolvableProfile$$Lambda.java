package net.minecraft.world.item.component;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import net.minecraft.world.entity.player.PlayerSkin;

// $VF: synthetic class
final class ResolvableProfile$$Lambda implements BiFunction {
   private ResolvableProfile$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return ResolvableProfile.create((Either<GameProfile, ResolvableProfile.Partial>)var1, (PlayerSkin.Patch)var2);
   }
}
