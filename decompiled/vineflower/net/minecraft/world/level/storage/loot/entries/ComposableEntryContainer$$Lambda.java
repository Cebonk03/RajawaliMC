package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;

// $VF: synthetic class
final class ComposableEntryContainer$$Lambda implements ComposableEntryContainer {
   private final ComposableEntryContainer arg$1;
   private final ComposableEntryContainer arg$2;

   private ComposableEntryContainer$$Lambda(ComposableEntryContainer var1, ComposableEntryContainer var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public boolean expand(LootContext var1, Consumer var2) {
      return this.arg$1.lambda$or$3(this.arg$2, var1, var2);
   }
}
