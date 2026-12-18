/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;

public interface OutgoingChatMessage {
    public Component content();

    public void sendToPlayer(ServerPlayer var1, boolean var2, ChatType.Bound var3);

    default public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType, @Nullable Component unsigned) {
        this.sendToPlayer(player, filtered, boundChatType);
    }

    public static OutgoingChatMessage create(PlayerChatMessage message) {
        return (OutgoingChatMessage)((Object)(message.isSystem() ? new Disguised(message.decoratedContent()) : new Player(message)));
    }

    public record Disguised(Component content) implements OutgoingChatMessage
    {
        private static transient /* synthetic */ String vLoznZtMxr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType) {
            this.sendToPlayer(player, filtered, boundChatType, null);
        }

        @Override
        public void sendToPlayer(ServerPlayer player, boolean filtered, ChatType.Bound boundChatType, @Nullable Component unsigned) {
            player.connection.sendDisguisedChatMessage(unsigned != null ? unsigned : this.content, boundChatType);
        }
    }

    public record Player(PlayerChatMessage message) implements OutgoingChatMessage
    {
        private static transient /* synthetic */ String TzviuQHVHf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
            PlayerChatMessage playerChatMessage2 = playerChatMessage = unsigned != null ? playerChatMessage.withUnsignedContent(unsigned) : playerChatMessage;
            if (!playerChatMessage.isFullyFiltered()) {
                player.connection.sendPlayerChatMessage(playerChatMessage, boundChatType);
            }
        }
    }
}

