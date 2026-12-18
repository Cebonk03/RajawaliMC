package net.minecraft.world.level.block.entity;

import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class FuelValues$Builder$$Lambda implements Predicate {
   private final TagKey arg$1;

   private FuelValues$Builder$$Lambda(TagKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return FuelValues.Builder.lambda$remove$0(this.arg$1, (Item)var1);
   }
}
