// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.Packet;

record ClientboundStoreCookiePacket(Identifier key, byte[] payload) implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundStoreCookiePacket> STREAM_CODEC;
    private static final int MAX_PAYLOAD_SIZE = 5120;
    public static final StreamCodec<ByteBuf, byte[]> PAYLOAD_STREAM_CODEC;
    
    private ClientboundStoreCookiePacket(final FriendlyByteBuf buffer) {
        this(buffer.readIdentifier(), ClientboundStoreCookiePacket.PAYLOAD_STREAM_CODEC.decode(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeIdentifier(this.key);
        ClientboundStoreCookiePacket.PAYLOAD_STREAM_CODEC.encode(buffer, this.payload);
    }
    
    @Override
    public PacketType<ClientboundStoreCookiePacket> type() {
        return CommonPacketTypes.CLIENTBOUND_STORE_COOKIE;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleStoreCookie(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundStoreCookiePacket::write, ClientboundStoreCookiePacket::new);
        PAYLOAD_STREAM_CODEC = ByteBufCodecs.byteArray(5120);
    }
}
