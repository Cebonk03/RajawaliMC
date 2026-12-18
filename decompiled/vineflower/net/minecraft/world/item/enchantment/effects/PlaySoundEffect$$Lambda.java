package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class PlaySoundEffect$$Lambda implements Function3 {
   private PlaySoundEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new PlaySoundEffect((List<Holder<SoundEvent>>)var1, (FloatProvider)var2, (FloatProvider)var3);
   }
}
