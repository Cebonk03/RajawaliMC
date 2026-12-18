package net.minecraft.world.item;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class Instrument$$Lambda implements Function4 {
   private Instrument$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new Instrument((Holder<SoundEvent>)var1, (Float)var2, (Float)var3, (Component)var4);
   }
}
