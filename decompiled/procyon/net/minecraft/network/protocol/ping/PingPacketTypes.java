// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.ping;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class PingPacketTypes
{
    public static final PacketType<ClientboundPongResponsePacket> CLIENTBOUND_PONG_RESPONSE;
    public static final PacketType<ServerboundPingRequestPacket> SERVERBOUND_PING_REQUEST;
    
    private static <T extends Packet<ClientPongPacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerPingPacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_PONG_RESPONSE = createClientbound("pong_response");
        SERVERBOUND_PING_REQUEST = createServerbound("ping_request");
    }
}
