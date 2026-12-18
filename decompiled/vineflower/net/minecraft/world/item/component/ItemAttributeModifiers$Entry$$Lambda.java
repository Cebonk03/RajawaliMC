package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

// $VF: synthetic class
final class ItemAttributeModifiers$Entry$$Lambda implements Function4 {
   private ItemAttributeModifiers$Entry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new ItemAttributeModifiers.Entry((Holder<Attribute>)var1, (AttributeModifier)var2, (EquipmentSlotGroup)var3, (ItemAttributeModifiers.Display)var4);
   }
}
