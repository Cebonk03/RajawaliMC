package net.minecraft.core.component.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.criterion.CollectionPredicate;
import net.minecraft.server.network.Filterable;

// $VF: synthetic class
final class WritableBookPredicate$$Lambda implements Function {
   private WritableBookPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new WritableBookPredicate((Optional<CollectionPredicate<Filterable<String>, WritableBookPredicate.PagePredicate>>)var1);
   }
}
