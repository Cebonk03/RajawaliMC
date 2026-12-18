// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.cookie;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.Packet;

record ServerboundCookieResponsePacket(Identifier key, byte[] payload) implements Packet<ServerCookiePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundCookieResponsePacket> STREAM_CODEC;
    
    private ServerboundCookieResponsePacket(final FriendlyByteBuf buffer) {
        this(buffer.readIdentifier(), buffer.readNullable(ClientboundStoreCookiePacket.PAYLOAD_STREAM_CODEC));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeIdentifier(this.key);
        buffer.writeNullable(this.payload, ClientboundStoreCookiePacket.PAYLOAD_STREAM_CODEC);
    }
    
    @Override
    public PacketType<ServerboundCookieResponsePacket> type() {
        return CookiePacketTypes.SERVERBOUND_COOKIE_RESPONSE;
    }
    
    @Override
    public void handle(final ServerCookiePacketListener handler) {
        handler.handleCookieResponse(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundCookieResponsePacket::write, ServerboundCookieResponsePacket::new);
    }
}
