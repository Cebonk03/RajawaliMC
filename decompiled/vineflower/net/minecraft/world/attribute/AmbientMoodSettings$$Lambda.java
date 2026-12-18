package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class AmbientMoodSettings$$Lambda implements Function4 {
   private AmbientMoodSettings$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new AmbientMoodSettings((Holder<SoundEvent>)var1, (Integer)var2, (Integer)var3, (Double)var4);
   }
}
