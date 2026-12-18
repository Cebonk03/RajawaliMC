// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.cookie;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.Packet;

record ClientboundCookieRequestPacket(Identifier key) implements Packet<ClientCookiePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundCookieRequestPacket> STREAM_CODEC;
    
    private ClientboundCookieRequestPacket(final FriendlyByteBuf buffer) {
        this(buffer.readIdentifier());
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeIdentifier(this.key);
    }
    
    @Override
    public PacketType<ClientboundCookieRequestPacket> type() {
        return CookiePacketTypes.CLIENTBOUND_COOKIE_REQUEST;
    }
    
    @Override
    public void handle(final ClientCookiePacketListener handler) {
        handler.handleRequestCookie(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundCookieRequestPacket::write, ClientboundCookieRequestPacket::new);
    }
}
