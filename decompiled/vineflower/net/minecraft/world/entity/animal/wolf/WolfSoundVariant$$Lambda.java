package net.minecraft.world.entity.animal.wolf;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class WolfSoundVariant$$Lambda implements Function6 {
   private WolfSoundVariant$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new WolfSoundVariant(
         (Holder<SoundEvent>)var1,
         (Holder<SoundEvent>)var2,
         (Holder<SoundEvent>)var3,
         (Holder<SoundEvent>)var4,
         (Holder<SoundEvent>)var5,
         (Holder<SoundEvent>)var6
      );
   }
}
