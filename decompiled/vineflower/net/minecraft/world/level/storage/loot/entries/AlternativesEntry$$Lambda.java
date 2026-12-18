package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;

// $VF: synthetic class
final class AlternativesEntry$$Lambda implements ComposableEntryContainer {
   private final List arg$1;

   private AlternativesEntry$$Lambda(List var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean expand(LootContext var1, Consumer var2) {
      return AlternativesEntry.lambda$compose$0(this.arg$1, var1, var2);
   }
}
