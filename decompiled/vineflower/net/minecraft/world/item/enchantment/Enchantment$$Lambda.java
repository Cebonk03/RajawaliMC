package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class Enchantment$$Lambda implements Function4 {
   private Enchantment$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new Enchantment((Component)var1, (Enchantment.EnchantmentDefinition)var2, (HolderSet<Enchantment>)var3, (DataComponentMap)var4);
   }
}
