package net.minecraft.world.item;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class CrossbowItem$ChargingSounds$$Lambda implements Function3 {
   private CrossbowItem$ChargingSounds$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CrossbowItem.ChargingSounds((Optional<Holder<SoundEvent>>)var1, (Optional<Holder<SoundEvent>>)var2, (Optional<Holder<SoundEvent>>)var3);
   }
}
