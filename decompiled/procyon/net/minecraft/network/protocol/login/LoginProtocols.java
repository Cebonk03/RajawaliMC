// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.CookiePacketTypes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.ProtocolInfoBuilder;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.SimpleUnboundProtocol;

public class LoginProtocols
{
    public static final SimpleUnboundProtocol<ServerLoginPacketListener, FriendlyByteBuf> SERVERBOUND_TEMPLATE;
    public static final ProtocolInfo<ServerLoginPacketListener> SERVERBOUND;
    public static final SimpleUnboundProtocol<ClientLoginPacketListener, FriendlyByteBuf> CLIENTBOUND_TEMPLATE;
    public static final ProtocolInfo<ClientLoginPacketListener> CLIENTBOUND;
    
    static {
        SERVERBOUND_TEMPLATE = ProtocolInfoBuilder.serverboundProtocol(ConnectionProtocol.LOGIN, protocolInfoBuilder -> protocolInfoBuilder.addPacket(LoginPacketTypes.SERVERBOUND_HELLO, ServerboundHelloPacket.STREAM_CODEC).addPacket(LoginPacketTypes.SERVERBOUND_KEY, (StreamCodec<? super ByteBuf, ServerboundKeyPacket>)ServerboundKeyPacket.STREAM_CODEC).addPacket(LoginPacketTypes.SERVERBOUND_CUSTOM_QUERY_ANSWER, (StreamCodec<? super ByteBuf, ServerboundCustomQueryAnswerPacket>)ServerboundCustomQueryAnswerPacket.STREAM_CODEC).addPacket(LoginPacketTypes.SERVERBOUND_LOGIN_ACKNOWLEDGED, ServerboundLoginAcknowledgedPacket.STREAM_CODEC).addPacket(CookiePacketTypes.SERVERBOUND_COOKIE_RESPONSE, (StreamCodec<? super ByteBuf, ServerboundCookieResponsePacket>)ServerboundCookieResponsePacket.STREAM_CODEC));
        SERVERBOUND = LoginProtocols.SERVERBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
        CLIENTBOUND_TEMPLATE = ProtocolInfoBuilder.clientboundProtocol(ConnectionProtocol.LOGIN, protocolInfoBuilder -> protocolInfoBuilder.addPacket(LoginPacketTypes.CLIENTBOUND_LOGIN_DISCONNECT, ClientboundLoginDisconnectPacket.STREAM_CODEC).addPacket(LoginPacketTypes.CLIENTBOUND_HELLO, (StreamCodec<? super ByteBuf, ClientboundHelloPacket>)ClientboundHelloPacket.STREAM_CODEC).addPacket(LoginPacketTypes.CLIENTBOUND_LOGIN_FINISHED, ClientboundLoginFinishedPacket.STREAM_CODEC).addPacket(LoginPacketTypes.CLIENTBOUND_LOGIN_COMPRESSION, (StreamCodec<? super ByteBuf, ClientboundLoginCompressionPacket>)ClientboundLoginCompressionPacket.STREAM_CODEC).addPacket(LoginPacketTypes.CLIENTBOUND_CUSTOM_QUERY, (StreamCodec<? super ByteBuf, ClientboundCustomQueryPacket>)ClientboundCustomQueryPacket.STREAM_CODEC).addPacket(CookiePacketTypes.CLIENTBOUND_COOKIE_REQUEST, (StreamCodec<? super ByteBuf, ClientboundCookieRequestPacket>)ClientboundCookieRequestPacket.STREAM_CODEC));
        CLIENTBOUND = LoginProtocols.CLIENTBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
    }
}
