/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.game;

import com.universeprojects.config.UniverseConfig;
import java.time.Instant;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import org.jspecify.annotations.Nullable;

public record ServerboundChatPacket(String message, Instant timeStamp, long salt, @Nullable MessageSignature signature, LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener>
{
    private final @Nullable MessageSignature signature;
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatPacket> STREAM_CODEC = Packet.codec(ServerboundChatPacket::write, ServerboundChatPacket::new);
    private static transient /* synthetic */ String labQaTGdVk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerboundChatPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(256), buffer.readInstant(), buffer.readLong(), buffer.readNullable(MessageSignature::read), new LastSeenMessages.Update(buffer));
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.message, 256);
        buffer.writeInstant(this.timeStamp);
        buffer.writeLong(this.salt);
        buffer.writeNullable(this.signature, MessageSignature::write);
        this.lastSeenMessages.write(buffer);
    }

    @Override
    public PacketType<ServerboundChatPacket> type() {
        return GamePacketTypes.SERVERBOUND_CHAT;
    }

    public @Nullable MessageSignature signature() {
        return UniverseConfig.disableChatReporting ? null : this.signature;
    }

    @Override
    public void handle(ServerGamePacketListener handler) {
        handler.handleChat(this);
    }
}

