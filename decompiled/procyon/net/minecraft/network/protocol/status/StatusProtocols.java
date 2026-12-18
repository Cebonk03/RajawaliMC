// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.PingPacketTypes;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.ProtocolInfoBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.ProtocolInfo;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.protocol.SimpleUnboundProtocol;

public class StatusProtocols
{
    public static final SimpleUnboundProtocol<ServerStatusPacketListener, ByteBuf> SERVERBOUND_TEMPLATE;
    public static final ProtocolInfo<ServerStatusPacketListener> SERVERBOUND;
    public static final SimpleUnboundProtocol<ClientStatusPacketListener, FriendlyByteBuf> CLIENTBOUND_TEMPLATE;
    public static final ProtocolInfo<ClientStatusPacketListener> CLIENTBOUND;
    
    static {
        SERVERBOUND_TEMPLATE = ProtocolInfoBuilder.serverboundProtocol(ConnectionProtocol.STATUS, protocolInfoBuilder -> protocolInfoBuilder.addPacket(StatusPacketTypes.SERVERBOUND_STATUS_REQUEST, ServerboundStatusRequestPacket.STREAM_CODEC).addPacket(PingPacketTypes.SERVERBOUND_PING_REQUEST, ServerboundPingRequestPacket.STREAM_CODEC));
        SERVERBOUND = StatusProtocols.SERVERBOUND_TEMPLATE.bind(byteBuf -> byteBuf);
        CLIENTBOUND_TEMPLATE = ProtocolInfoBuilder.clientboundProtocol(ConnectionProtocol.STATUS, protocolInfoBuilder -> protocolInfoBuilder.addPacket(StatusPacketTypes.CLIENTBOUND_STATUS_RESPONSE, ClientboundStatusResponsePacket.STREAM_CODEC).addPacket(PingPacketTypes.CLIENTBOUND_PONG_RESPONSE, (StreamCodec<? super ByteBuf, ClientboundPongResponsePacket>)ClientboundPongResponsePacket.STREAM_CODEC));
        CLIENTBOUND = StatusProtocols.CLIENTBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
    }
}
