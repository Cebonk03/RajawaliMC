package net.minecraft.world.item.alchemy;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;

// $VF: synthetic class
final class PotionContents$$Lambda implements Function4 {
   private PotionContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new PotionContents((Optional<Holder<Potion>>)var1, (Optional<Integer>)var2, (List<MobEffectInstance>)var3, (Optional<String>)var4);
   }
}
