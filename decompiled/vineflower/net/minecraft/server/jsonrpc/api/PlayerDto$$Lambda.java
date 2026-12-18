package net.minecraft.server.jsonrpc.api;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;

// $VF: synthetic class
final class PlayerDto$$Lambda implements BiFunction {
   private PlayerDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PlayerDto((Optional<UUID>)var1, (Optional<String>)var2);
   }
}
