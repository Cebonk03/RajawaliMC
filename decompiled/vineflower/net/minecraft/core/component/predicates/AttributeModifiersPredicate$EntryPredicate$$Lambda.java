package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

// $VF: synthetic class
final class AttributeModifiersPredicate$EntryPredicate$$Lambda implements Function5 {
   private AttributeModifiersPredicate$EntryPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new AttributeModifiersPredicate.EntryPredicate(
         (Optional<HolderSet<Attribute>>)var1,
         (Optional<Identifier>)var2,
         (MinMaxBounds.Doubles)var3,
         (Optional<AttributeModifier.Operation>)var4,
         (Optional<EquipmentSlotGroup>)var5
      );
   }
}
