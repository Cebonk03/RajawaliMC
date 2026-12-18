// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.ProtocolInfoBuilder;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.SimpleUnboundProtocol;

public class HandshakeProtocols
{
    public static final SimpleUnboundProtocol<ServerHandshakePacketListener, FriendlyByteBuf> SERVERBOUND_TEMPLATE;
    public static final ProtocolInfo<ServerHandshakePacketListener> SERVERBOUND;
    
    static {
        SERVERBOUND_TEMPLATE = ProtocolInfoBuilder.serverboundProtocol(ConnectionProtocol.HANDSHAKING, protocolInfoBuilder -> protocolInfoBuilder.addPacket(HandshakePacketTypes.CLIENT_INTENTION, ClientIntentionPacket.STREAM_CODEC));
        SERVERBOUND = HandshakeProtocols.SERVERBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
    }
}
