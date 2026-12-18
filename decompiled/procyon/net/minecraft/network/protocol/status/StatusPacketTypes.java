// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class StatusPacketTypes
{
    public static final PacketType<ClientboundStatusResponsePacket> CLIENTBOUND_STATUS_RESPONSE;
    public static final PacketType<ServerboundStatusRequestPacket> SERVERBOUND_STATUS_REQUEST;
    
    private static <T extends Packet<ClientStatusPacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerStatusPacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_STATUS_RESPONSE = createClientbound("status_response");
        SERVERBOUND_STATUS_REQUEST = createServerbound("status_request");
    }
}
