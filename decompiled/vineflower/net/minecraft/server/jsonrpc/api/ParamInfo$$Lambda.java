package net.minecraft.server.jsonrpc.api;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class ParamInfo$$Lambda implements Function3 {
   private ParamInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ParamInfo((String)var1, (Schema)var2, (Boolean)var3);
   }
}
