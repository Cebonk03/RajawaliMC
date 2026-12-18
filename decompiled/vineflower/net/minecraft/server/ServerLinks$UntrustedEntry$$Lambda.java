package net.minecraft.server;

import com.mojang.datafixers.util.Either;
import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class ServerLinks$UntrustedEntry$$Lambda implements BiFunction {
   private ServerLinks$UntrustedEntry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ServerLinks.UntrustedEntry((Either<ServerLinks.KnownLinkType, Component>)var1, (String)var2);
   }
}
