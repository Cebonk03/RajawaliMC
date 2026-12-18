package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

// $VF: synthetic class
final class Consumable$$Lambda implements Function5 {
   private Consumable$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new Consumable((Float)var1, (ItemUseAnimation)var2, (Holder<SoundEvent>)var3, (Boolean)var4, (List<ConsumeEffect>)var5);
   }
}
