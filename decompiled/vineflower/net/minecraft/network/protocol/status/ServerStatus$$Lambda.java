package net.minecraft.network.protocol.status;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class ServerStatus$$Lambda implements Function5 {
   private ServerStatus$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new ServerStatus(
         (Component)var1, (Optional<ServerStatus.Players>)var2, (Optional<ServerStatus.Version>)var3, (Optional<ServerStatus.Favicon>)var4, (Boolean)var5
      );
   }
}
