// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.handshake;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class HandshakePacketTypes
{
    public static final PacketType<ClientIntentionPacket> CLIENT_INTENTION;
    
    private static <T extends Packet<ServerHandshakePacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENT_INTENTION = createServerbound("intention");
    }
}
