package net.minecraft.world.item.equipment;

import com.mojang.datafixers.util.Function11;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;

// $VF: synthetic class
final class Equippable$$Lambda implements Function11 {
   private Equippable$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10, Object var11
   ) {
      return new Equippable(
         (EquipmentSlot)var1,
         (Holder<SoundEvent>)var2,
         (Optional<ResourceKey<EquipmentAsset>>)var3,
         (Optional<Identifier>)var4,
         (Optional<HolderSet<EntityType<?>>>)var5,
         (Boolean)var6,
         (Boolean)var7,
         (Boolean)var8,
         (Boolean)var9,
         (Boolean)var10,
         (Holder<SoundEvent>)var11
      );
   }
}
