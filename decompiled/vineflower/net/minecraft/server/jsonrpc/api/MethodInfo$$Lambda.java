package net.minecraft.server.jsonrpc.api;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class MethodInfo$$Lambda implements Function3 {
   private MethodInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new MethodInfo((String)var1, (Optional)var2, (Optional)var3);
   }
}
