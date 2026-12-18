// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.cookie;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class CookiePacketTypes
{
    public static final PacketType<ClientboundCookieRequestPacket> CLIENTBOUND_COOKIE_REQUEST;
    public static final PacketType<ServerboundCookieResponsePacket> SERVERBOUND_COOKIE_RESPONSE;
    
    private static <T extends Packet<ClientCookiePacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerCookiePacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_COOKIE_REQUEST = createClientbound("cookie_request");
        SERVERBOUND_COOKIE_RESPONSE = createServerbound("cookie_response");
    }
}
