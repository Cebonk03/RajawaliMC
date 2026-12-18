package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.criterion.CollectionPredicate;
import net.minecraft.world.item.component.ItemAttributeModifiers;

// $VF: synthetic class
final class AttributeModifiersPredicate$$Lambda implements Function {
   private AttributeModifiersPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AttributeModifiersPredicate((Optional<CollectionPredicate<ItemAttributeModifiers.Entry, AttributeModifiersPredicate.EntryPredicate>>)var1);
   }
}
