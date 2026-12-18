package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

// $VF: synthetic class
final class KineticWeapon$$Lambda implements Function9 {
   private KineticWeapon$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new KineticWeapon(
         (Integer)var1,
         (Integer)var2,
         (Optional<KineticWeapon.Condition>)var3,
         (Optional<KineticWeapon.Condition>)var4,
         (Optional<KineticWeapon.Condition>)var5,
         (Float)var6,
         (Float)var7,
         (Optional<Holder<SoundEvent>>)var8,
         (Optional<Holder<SoundEvent>>)var9
      );
   }
}
