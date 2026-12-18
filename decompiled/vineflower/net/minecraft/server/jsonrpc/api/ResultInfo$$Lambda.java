package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;

// $VF: synthetic class
final class ResultInfo$$Lambda implements BiFunction {
   private ResultInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ResultInfo((String)var1, (Schema)var2);
   }
}
