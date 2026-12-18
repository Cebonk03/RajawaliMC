package net.minecraft.world.level.storage.loot.entries;

import java.util.List;

// $VF: synthetic class
final class SequentialEntry$$Lambda implements CompositeEntryBase.CompositeEntryConstructor {
   private SequentialEntry$$Lambda() {
   }

   @Override
   public CompositeEntryBase create(List var1, List var2) {
      return new SequentialEntry(var1, var2);
   }
}
