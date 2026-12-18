package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.permissions.PermissionLevel;

// $VF: synthetic class
final class OperatorService$OperatorDto$$Lambda implements Function3 {
   private OperatorService$OperatorDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new OperatorService.OperatorDto((PlayerDto)var1, (Optional<PermissionLevel>)var2, (Optional<Boolean>)var3);
   }
}
