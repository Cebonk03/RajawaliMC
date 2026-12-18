package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;

public interface OutgoingChatMessage {
   Component content();

   void sendToPlayer(ServerPlayer var1, boolean var2, ChatType.Bound var3);

   default void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType, @Nullable Component unsigned) {
      this.sendToPlayer(player, filtered, boundChatType);
   }

   static OutgoingChatMessage create(PlayerChatMessage message) {
      return (OutgoingChatMessage)(message.isSystem() ? new OutgoingChatMessage.Disguised(message.decoratedContent()) : new OutgoingChatMessage.Player(message));
   }

   record Disguised(Component content) implements OutgoingChatMessage {
      @Override
      public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType) {
         this.sendToPlayer(player, filtered, boundChatType, null);
      }

      @Override
      public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType, @Nullable Component unsigned) {
         player.connection.sendDisguisedChatMessage(unsigned != null ? unsigned : this.content, boundChatType);
      }
   }

   record Player(PlayerChatMessage message) implements OutgoingChatMessage {
      @Override
      public Component content() {
         return this.message.decoratedContent();
      }

      @Override
      public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType) {
         this.sendToPlayer(player, filtered, boundChatType, null);
      }

      @Override
      public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType, @Nullable Component unsigned) {
         PlayerChatMessage playerChatMessage = this.message.filter(filtered);
         playerChatMessage = unsigned != null ? playerChatMessage.withUnsignedContent(unsigned) : playerChatMessage;
         if (!playerChatMessage.isFullyFiltered()) {
            player.connection.sendPlayerChatMessage(playerChatMessage, boundChatType);
         }
      }
   }
}
