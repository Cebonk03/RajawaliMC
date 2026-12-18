package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class SetAttributesFunction$Modifier$$Lambda implements Function5 {
   private SetAttributesFunction$Modifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new SetAttributesFunction.Modifier(
         (Identifier)var1, (Holder<Attribute>)var2, (AttributeModifier.Operation)var3, (NumberProvider)var4, (List<EquipmentSlotGroup>)var5
      );
   }
}
