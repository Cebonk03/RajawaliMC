package net.minecraft.world.level.gamerules;

import java.util.function.Consumer;

// $VF: synthetic class
final class GameRules$$Lambda implements Consumer {
   private final GameRuleTypeVisitor arg$1;

   private GameRules$$Lambda(GameRuleTypeVisitor var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      GameRules.lambda$visitGameRuleTypes$3(this.arg$1, (GameRule)var1);
   }
}
