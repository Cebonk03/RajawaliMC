package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.criterion.CollectionPredicate;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class ContainerPredicate$$Lambda implements Function {
   private ContainerPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ContainerPredicate((Optional<CollectionPredicate<ItemStack, ItemPredicate>>)var1);
   }
}
