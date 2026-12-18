package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Function;

// $VF: synthetic class
final class LootPoolEntries$$Lambda implements Function {
   private LootPoolEntries$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((LootPoolEntryType)var1).codec();
   }
}
