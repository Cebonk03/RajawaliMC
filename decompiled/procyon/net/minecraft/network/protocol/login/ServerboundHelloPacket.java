// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.UUID;
import net.minecraft.network.protocol.Packet;

record ServerboundHelloPacket(String name, UUID profileId) implements Packet<ServerLoginPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundHelloPacket> STREAM_CODEC;
    
    private ServerboundHelloPacket(final FriendlyByteBuf buffer) {
        this(buffer.readUtf(16), buffer.readUUID());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUtf(this.name, 16);
        buffer.writeUUID(this.profileId);
    }
    
    @Override
    public PacketType<ServerboundHelloPacket> type() {
        return LoginPacketTypes.SERVERBOUND_HELLO;
    }
    
    @Override
    public void handle(final ServerLoginPacketListener handler) {
        handler.handleHello(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundHelloPacket::write, ServerboundHelloPacket::new);
    }
}
