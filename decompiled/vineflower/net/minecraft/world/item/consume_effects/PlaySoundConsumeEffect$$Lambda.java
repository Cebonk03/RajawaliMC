package net.minecraft.world.item.consume_effects;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class PlaySoundConsumeEffect$$Lambda implements Function {
   private PlaySoundConsumeEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new PlaySoundConsumeEffect((Holder<SoundEvent>)var1);
   }
}
