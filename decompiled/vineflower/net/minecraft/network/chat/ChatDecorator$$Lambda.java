package net.minecraft.network.chat;

import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ServerPlayer;

// $VF: synthetic class
final class ChatDecorator$$Lambda implements ChatDecorator {
   private ChatDecorator$$Lambda() {
   }

   @Override
   public CompletableFuture decorate(ServerPlayer var1, Component var2) {
      return ChatDecorator.lambda$static$0(var1, var2);
   }
}
