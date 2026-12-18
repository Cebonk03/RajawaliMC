package net.minecraft.server.jsonrpc.methods;

import java.util.function.Function;
import net.minecraft.world.level.gamerules.GameRule;

// $VF: synthetic class
final class GameRulesService$GameRuleUpdate$$Lambda implements Function {
   private GameRulesService$GameRuleUpdate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return GameRulesService.GameRuleUpdate.getValueCodec((GameRule)var1);
   }
}
