package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class Enchantment$EnchantmentDefinition$$Lambda implements Function8 {
   private Enchantment$EnchantmentDefinition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8) {
      return new Enchantment.EnchantmentDefinition(
         (HolderSet<Item>)var1,
         (Optional<HolderSet<Item>>)var2,
         (Integer)var3,
         (Integer)var4,
         (Enchantment.Cost)var5,
         (Enchantment.Cost)var6,
         (Integer)var7,
         (List<EquipmentSlotGroup>)var8
      );
   }
}
