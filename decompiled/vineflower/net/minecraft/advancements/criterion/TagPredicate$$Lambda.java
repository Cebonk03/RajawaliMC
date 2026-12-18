package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import net.minecraft.tags.TagKey;

// $VF: synthetic class
final class TagPredicate$$Lambda implements BiFunction {
   private TagPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TagPredicate((TagKey)var1, (Boolean)var2);
   }
}
