package net.minecraft.core.component.predicates;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.advancements.criterion.CollectionPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;

// $VF: synthetic class
final class WrittenBookPredicate$$Lambda implements Function5 {
   private WrittenBookPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new WrittenBookPredicate(
         (Optional<CollectionPredicate<Filterable<Component>, WrittenBookPredicate.PagePredicate>>)var1,
         (Optional<String>)var2,
         (Optional<String>)var3,
         (MinMaxBounds.Ints)var4,
         (Optional<Boolean>)var5
      );
   }
}
