package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class PiercingWeapon$$Lambda implements Function4 {
   private PiercingWeapon$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new PiercingWeapon((Boolean)var1, (Boolean)var2, (Optional<Holder<SoundEvent>>)var3, (Optional<Holder<SoundEvent>>)var4);
   }
}
