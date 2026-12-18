// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;

public interface OutgoingChatMessage
{
    Component content();
    
    void sendToPlayer(final ServerPlayer p0, final boolean p1, final ChatType.Bound p2);
    
    default void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound boundChatType, @Nullable final Component unsigned) {
        this.sendToPlayer(player, filtered, boundChatType);
    }
    
    default OutgoingChatMessage create(final PlayerChatMessage message) {
        return message.isSystem() ? new Disguised(message.decoratedContent()) : new Player(message);
    }
    
    record Disguised(Component content) implements OutgoingChatMessage {
        @Override
        public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound boundChatType) {
            this.sendToPlayer(player, filtered, boundChatType, null);
        }
        
        @Override
        public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound boundChatType, @Nullable final Component unsigned) {
            player.connection.sendDisguisedChatMessage((unsigned != null) ? unsigned : this.content, boundChatType);
        }
    }
    
    record Player(PlayerChatMessage message) implements OutgoingChatMessage {
        @Override
        public Component content() {
            return this.message.decoratedContent();
        }
        
        @Override
        public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound boundChatType) {
            this.sendToPlayer(player, filtered, boundChatType, null);
        }
        
        @Override
        public void sendToPlayer(final ServerPlayer player, final boolean filtered, final ChatType.Bound boundChatType, @Nullable final Component unsigned) {
            PlayerChatMessage playerChatMessage = this.message.filter(filtered);
            playerChatMessage = ((unsigned != null) ? playerChatMessage.withUnsignedContent(unsigned) : playerChatMessage);
            if (!playerChatMessage.isFullyFiltered()) {
                player.connection.sendPlayerChatMessage(playerChatMessage, boundChatType);
            }
        }
    }
}
