package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;

// $VF: synthetic class
final class BanlistService$UserBanDto$$Lambda implements Function4 {
   private BanlistService$UserBanDto$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BanlistService.UserBanDto((PlayerDto)var1, (Optional<String>)var2, (Optional<String>)var3, (Optional<Instant>)var4);
   }
}
