package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.sounds.Music;

// $VF: synthetic class
final class BackgroundMusic$$Lambda implements Function3 {
   private BackgroundMusic$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new BackgroundMusic((Optional<Music>)var1, (Optional<Music>)var2, (Optional<Music>)var3);
   }
}
