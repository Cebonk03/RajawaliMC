package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function12;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

// $VF: synthetic class
final class ExplodeEffect$$Lambda implements Function12 {
   private ExplodeEffect$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12
   ) {
      return new ExplodeEffect(
         (Boolean)var1,
         (Optional<Holder<DamageType>>)var2,
         (Optional<LevelBasedValue>)var3,
         (Optional<HolderSet<Block>>)var4,
         (Vec3)var5,
         (LevelBasedValue)var6,
         (Boolean)var7,
         (Level.ExplosionInteraction)var8,
         (ParticleOptions)var9,
         (ParticleOptions)var10,
         (WeightedList<ExplosionParticleInfo>)var11,
         (Holder<SoundEvent>)var12
      );
   }
}
