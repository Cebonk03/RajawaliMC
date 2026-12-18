package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;

// $VF: synthetic class
final class NestedLootTable$$Lambda implements Consumer {
   private final ValidationContext arg$1;

   private NestedLootTable$$Lambda(ValidationContext var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      NestedLootTable.lambda$validate$7(this.arg$1, (LootTable)var1);
   }
}
