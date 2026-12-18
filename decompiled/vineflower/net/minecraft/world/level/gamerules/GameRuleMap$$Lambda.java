package net.minecraft.world.level.gamerules;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.function.Consumer;

// $VF: synthetic class
final class GameRuleMap$$Lambda implements Consumer {
   private final Reference2ObjectOpenHashMap arg$1;

   private GameRuleMap$$Lambda(Reference2ObjectOpenHashMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      GameRuleMap.lambda$of$0(this.arg$1, (GameRule)var1);
   }
}
