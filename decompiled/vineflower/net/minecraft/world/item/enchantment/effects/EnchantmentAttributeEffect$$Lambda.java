package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class EnchantmentAttributeEffect$$Lambda implements Function4 {
   private EnchantmentAttributeEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new EnchantmentAttributeEffect((Identifier)var1, (Holder<Attribute>)var2, (LevelBasedValue)var3, (AttributeModifier.Operation)var4);
   }
}
