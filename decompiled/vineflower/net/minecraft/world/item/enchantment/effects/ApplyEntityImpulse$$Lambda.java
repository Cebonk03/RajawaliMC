package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.phys.Vec3;

// $VF: synthetic class
final class ApplyEntityImpulse$$Lambda implements Function3 {
   private ApplyEntityImpulse$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ApplyEntityImpulse((Vec3)var1, (Vec3)var2, (LevelBasedValue)var3);
   }
}
