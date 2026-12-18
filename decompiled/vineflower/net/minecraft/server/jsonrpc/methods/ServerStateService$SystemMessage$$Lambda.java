package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;

// $VF: synthetic class
final class ServerStateService$SystemMessage$$Lambda implements Function3 {
   private ServerStateService$SystemMessage$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ServerStateService.SystemMessage((Message)var1, (Boolean)var2, (Optional<List<PlayerDto>>)var3);
   }
}
