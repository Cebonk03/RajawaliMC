package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.damagesource.DamageType;

// $VF: synthetic class
final class BlocksAttacks$DamageReduction$$Lambda implements Function4 {
   private BlocksAttacks$DamageReduction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BlocksAttacks.DamageReduction((Float)var1, (Optional<HolderSet<DamageType>>)var2, (Float)var3, (Float)var4);
   }
}
