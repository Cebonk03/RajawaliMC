package io.papermc.paper.registry;

import java.util.function.Predicate;
import org.bukkit.entity.EntityType;

// $VF: synthetic class
final class PaperSimpleRegistry$$Lambda implements Predicate {
   private PaperSimpleRegistry$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return PaperSimpleRegistry.lambda$entityType$0((EntityType)var1);
   }
}
