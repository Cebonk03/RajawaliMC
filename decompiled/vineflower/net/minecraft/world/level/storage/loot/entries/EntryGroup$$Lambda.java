package net.minecraft.world.level.storage.loot.entries;

import java.util.List;

// $VF: synthetic class
final class EntryGroup$$Lambda implements CompositeEntryBase.CompositeEntryConstructor {
   private EntryGroup$$Lambda() {
   }

   @Override
   public CompositeEntryBase create(List var1, List var2) {
      return new EntryGroup(var1, var2);
   }
}
