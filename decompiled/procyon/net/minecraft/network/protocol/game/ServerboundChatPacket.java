// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.MessageSignature;
import java.time.Instant;
import net.minecraft.network.protocol.Packet;

record ServerboundChatPacket(String message, Instant timeStamp, long salt, MessageSignature signature, LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatPacket> STREAM_CODEC;
    
    private ServerboundChatPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(256), buffer.readInstant(), buffer.readLong(), buffer.readNullable(MessageSignature::read), new LastSeenMessages.Update(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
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
    
    public MessageSignature signature() {
        return UniverseConfig.disableChatReporting ? null : this.signature;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleChat(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundChatPacket::write, ServerboundChatPacket::new);
    }
}
