package net.minecraft.world.level.storage.loot;

import java.util.function.Function;
import net.minecraft.world.item.DyeColor;

// $VF: synthetic class
final class BuiltInLootTables$$Lambda implements Function {
   private final String arg$1;

   private BuiltInLootTables$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return BuiltInLootTables.lambda$makeDyeKeyMap$0(this.arg$1, (DyeColor)var1);
   }
}
