package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class MethodInfo$Named$$Lambda implements BiFunction {
   private MethodInfo$Named$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MethodInfo.Named((Identifier)var1, (MethodInfo)var2);
   }
}
