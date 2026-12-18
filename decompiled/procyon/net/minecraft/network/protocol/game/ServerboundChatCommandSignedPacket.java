// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.commands.arguments.ArgumentSignatures;
import java.time.Instant;
import net.minecraft.network.protocol.Packet;

record ServerboundChatCommandSignedPacket(String command, Instant timeStamp, long salt, ArgumentSignatures argumentSignatures, LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundChatCommandSignedPacket> STREAM_CODEC;
    
    private ServerboundChatCommandSignedPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(ServerboundChatCommandPacket.MAX_CHAT_PACKET_INPUT_SIZE), buffer.readInstant(), buffer.readLong(), new ArgumentSignatures(buffer), new LastSeenMessages.Update(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.command);
        buffer.writeInstant(this.timeStamp);
        buffer.writeLong(this.salt);
        this.argumentSignatures.write(buffer);
        this.lastSeenMessages.write(buffer);
    }
    
    @Override
    public PacketType<ServerboundChatCommandSignedPacket> type() {
        return GamePacketTypes.SERVERBOUND_CHAT_COMMAND_SIGNED;
    }
    
    public ArgumentSignatures argumentSignatures() {
        return UniverseConfig.disableChatReporting ? ArgumentSignatures.EMPTY : this.argumentSignatures;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSignedChatCommand(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundChatCommandSignedPacket::write, ServerboundChatCommandSignedPacket::new);
    }
}
