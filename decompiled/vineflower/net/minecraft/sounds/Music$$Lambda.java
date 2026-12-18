package net.minecraft.sounds;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class Music$$Lambda implements Function4 {
   private Music$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new Music((Holder<SoundEvent>)var1, (Integer)var2, (Integer)var3, (Boolean)var4);
   }
}
