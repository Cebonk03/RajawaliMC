// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class LoginPacketTypes
{
    public static final PacketType<ClientboundCustomQueryPacket> CLIENTBOUND_CUSTOM_QUERY;
    public static final PacketType<ClientboundLoginFinishedPacket> CLIENTBOUND_LOGIN_FINISHED;
    public static final PacketType<ClientboundHelloPacket> CLIENTBOUND_HELLO;
    public static final PacketType<ClientboundLoginCompressionPacket> CLIENTBOUND_LOGIN_COMPRESSION;
    public static final PacketType<ClientboundLoginDisconnectPacket> CLIENTBOUND_LOGIN_DISCONNECT;
    public static final PacketType<ServerboundCustomQueryAnswerPacket> SERVERBOUND_CUSTOM_QUERY_ANSWER;
    public static final PacketType<ServerboundHelloPacket> SERVERBOUND_HELLO;
    public static final PacketType<ServerboundKeyPacket> SERVERBOUND_KEY;
    public static final PacketType<ServerboundLoginAcknowledgedPacket> SERVERBOUND_LOGIN_ACKNOWLEDGED;
    
    private static <T extends Packet<ClientLoginPacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerLoginPacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_CUSTOM_QUERY = createClientbound("custom_query");
        CLIENTBOUND_LOGIN_FINISHED = createClientbound("login_finished");
        CLIENTBOUND_HELLO = createClientbound("hello");
        CLIENTBOUND_LOGIN_COMPRESSION = createClientbound("login_compression");
        CLIENTBOUND_LOGIN_DISCONNECT = createClientbound("login_disconnect");
        SERVERBOUND_CUSTOM_QUERY_ANSWER = createServerbound("custom_query_answer");
        SERVERBOUND_HELLO = createServerbound("hello");
        SERVERBOUND_KEY = createServerbound("key");
        SERVERBOUND_LOGIN_ACKNOWLEDGED = createServerbound("login_acknowledged");
    }
}
