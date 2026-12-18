package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function7;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

// $VF: synthetic class
final class BlocksAttacks$$Lambda implements Function7 {
   private BlocksAttacks$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new BlocksAttacks(
         (Float)var1,
         (Float)var2,
         (List<BlocksAttacks.DamageReduction>)var3,
         (BlocksAttacks.ItemDamageFunction)var4,
         (Optional<TagKey<DamageType>>)var5,
         (Optional<Holder<SoundEvent>>)var6,
         (Optional<Holder<SoundEvent>>)var7
      );
   }
}
