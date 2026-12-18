package net.minecraft.server.jsonrpc.methods;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.jsonrpc.api.PlayerDto;

// $VF: synthetic class
final class PlayerService$KickDto$$Lambda implements BiFunction {
   private PlayerService$KickDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PlayerService.KickDto((PlayerDto)var1, (Optional<Message>)var2);
   }
}
