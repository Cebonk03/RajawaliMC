package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.jsonrpc.api.PlayerDto;

// $VF: synthetic class
final class ServerStateService$ServerState$$Lambda implements Function3 {
   private ServerStateService$ServerState$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ServerStateService.ServerState((Boolean)var1, (List<PlayerDto>)var2, (ServerStatus.Version)var3);
   }
}
