package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class AmbientSounds$$Lambda implements Function3 {
   private AmbientSounds$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new AmbientSounds((Optional<Holder<SoundEvent>>)var1, (Optional<AmbientMoodSettings>)var2, (List<AmbientAdditionsSettings>)var3);
   }
}
