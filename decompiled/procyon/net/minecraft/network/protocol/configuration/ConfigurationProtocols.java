// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.CookiePacketTypes;
import net.minecraft.network.protocol.ProtocolInfoBuilder;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.SimpleUnboundProtocol;

public class ConfigurationProtocols
{
    public static final SimpleUnboundProtocol<ServerConfigurationPacketListener, FriendlyByteBuf> SERVERBOUND_TEMPLATE;
    public static final ProtocolInfo<ServerConfigurationPacketListener> SERVERBOUND;
    public static final SimpleUnboundProtocol<ClientConfigurationPacketListener, FriendlyByteBuf> CLIENTBOUND_TEMPLATE;
    public static final ProtocolInfo<ClientConfigurationPacketListener> CLIENTBOUND;
    
    static {
        SERVERBOUND_TEMPLATE = ProtocolInfoBuilder.serverboundProtocol(ConnectionProtocol.CONFIGURATION, protocolInfoBuilder -> protocolInfoBuilder.addPacket(CommonPacketTypes.SERVERBOUND_CLIENT_INFORMATION, ServerboundClientInformationPacket.STREAM_CODEC).addPacket(CookiePacketTypes.SERVERBOUND_COOKIE_RESPONSE, (StreamCodec<? super ByteBuf, ServerboundCookieResponsePacket>)ServerboundCookieResponsePacket.STREAM_CODEC).addPacket(CommonPacketTypes.SERVERBOUND_CUSTOM_PAYLOAD, (StreamCodec<? super ByteBuf, ServerboundCustomPayloadPacket>)ServerboundCustomPayloadPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.SERVERBOUND_FINISH_CONFIGURATION, ServerboundFinishConfigurationPacket.STREAM_CODEC).addPacket(CommonPacketTypes.SERVERBOUND_KEEP_ALIVE, (StreamCodec<? super ByteBuf, ServerboundKeepAlivePacket>)ServerboundKeepAlivePacket.STREAM_CODEC).addPacket(CommonPacketTypes.SERVERBOUND_PONG, (StreamCodec<? super ByteBuf, ServerboundPongPacket>)ServerboundPongPacket.STREAM_CODEC).addPacket(CommonPacketTypes.SERVERBOUND_RESOURCE_PACK, (StreamCodec<? super ByteBuf, ServerboundResourcePackPacket>)ServerboundResourcePackPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.SERVERBOUND_SELECT_KNOWN_PACKS, ServerboundSelectKnownPacks.STREAM_CODEC).addPacket(CommonPacketTypes.SERVERBOUND_CUSTOM_CLICK_ACTION, ServerboundCustomClickActionPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.SERVERBOUND_ACCEPT_CODE_OF_CONDUCT, ServerboundAcceptCodeOfConductPacket.STREAM_CODEC));
        SERVERBOUND = ConfigurationProtocols.SERVERBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
        CLIENTBOUND_TEMPLATE = ProtocolInfoBuilder.clientboundProtocol(ConnectionProtocol.CONFIGURATION, protocolInfoBuilder -> protocolInfoBuilder.addPacket(CookiePacketTypes.CLIENTBOUND_COOKIE_REQUEST, ClientboundCookieRequestPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_CUSTOM_PAYLOAD, (StreamCodec<? super ByteBuf, ClientboundCustomPayloadPacket>)ClientboundCustomPayloadPacket.CONFIG_STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_DISCONNECT, ClientboundDisconnectPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_FINISH_CONFIGURATION, ClientboundFinishConfigurationPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_KEEP_ALIVE, (StreamCodec<? super ByteBuf, ClientboundKeepAlivePacket>)ClientboundKeepAlivePacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_PING, (StreamCodec<? super ByteBuf, ClientboundPingPacket>)ClientboundPingPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_RESET_CHAT, ClientboundResetChatPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_REGISTRY_DATA, (StreamCodec<? super ByteBuf, ClientboundRegistryDataPacket>)ClientboundRegistryDataPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_POP, (StreamCodec<? super ByteBuf, ClientboundResourcePackPopPacket>)ClientboundResourcePackPopPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_PUSH, ClientboundResourcePackPushPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_STORE_COOKIE, (StreamCodec<? super ByteBuf, ClientboundStoreCookiePacket>)ClientboundStoreCookiePacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_TRANSFER, (StreamCodec<? super ByteBuf, ClientboundTransferPacket>)ClientboundTransferPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_UPDATE_ENABLED_FEATURES, (StreamCodec<? super ByteBuf, ClientboundUpdateEnabledFeaturesPacket>)ClientboundUpdateEnabledFeaturesPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_UPDATE_TAGS, (StreamCodec<? super ByteBuf, ClientboundUpdateTagsPacket>)ClientboundUpdateTagsPacket.STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_SELECT_KNOWN_PACKS, ClientboundSelectKnownPacks.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_CUSTOM_REPORT_DETAILS, ClientboundCustomReportDetailsPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_SERVER_LINKS, ClientboundServerLinksPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_CLEAR_DIALOG, ClientboundClearDialogPacket.STREAM_CODEC).addPacket(CommonPacketTypes.CLIENTBOUND_SHOW_DIALOG, ClientboundShowDialogPacket.CONTEXT_FREE_STREAM_CODEC).addPacket(ConfigurationPacketTypes.CLIENTBOUND_CODE_OF_CONDUCT, ClientboundCodeOfConductPacket.STREAM_CODEC));
        CLIENTBOUND = ConfigurationProtocols.CLIENTBOUND_TEMPLATE.bind(FriendlyByteBuf::new);
    }
}
