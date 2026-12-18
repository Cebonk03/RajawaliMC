package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;

// $VF: synthetic class
final class ItemPredicate$$Lambda implements Function3 {
   private ItemPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ItemPredicate((Optional<HolderSet<Item>>)var1, (MinMaxBounds.Ints)var2, (DataComponentMatchers)var3);
   }
}
