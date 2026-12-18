package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.CollectionPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.item.component.FireworkExplosion;

// $VF: synthetic class
final class FireworksPredicate$$Lambda implements BiFunction {
   private FireworksPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FireworksPredicate(
         (Optional<CollectionPredicate<FireworkExplosion, FireworkExplosionPredicate.FireworkPredicate>>)var1, (MinMaxBounds.Ints)var2
      );
   }
}
