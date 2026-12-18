// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class CommonPacketTypes
{
    public static final PacketType<ClientboundClearDialogPacket> CLIENTBOUND_CLEAR_DIALOG;
    public static final PacketType<ClientboundCustomPayloadPacket> CLIENTBOUND_CUSTOM_PAYLOAD;
    public static final PacketType<ClientboundCustomReportDetailsPacket> CLIENTBOUND_CUSTOM_REPORT_DETAILS;
    public static final PacketType<ClientboundDisconnectPacket> CLIENTBOUND_DISCONNECT;
    public static final PacketType<ClientboundKeepAlivePacket> CLIENTBOUND_KEEP_ALIVE;
    public static final PacketType<ClientboundPingPacket> CLIENTBOUND_PING;
    public static final PacketType<ClientboundResourcePackPopPacket> CLIENTBOUND_RESOURCE_PACK_POP;
    public static final PacketType<ClientboundResourcePackPushPacket> CLIENTBOUND_RESOURCE_PACK_PUSH;
    public static final PacketType<ClientboundServerLinksPacket> CLIENTBOUND_SERVER_LINKS;
    public static final PacketType<ClientboundShowDialogPacket> CLIENTBOUND_SHOW_DIALOG;
    public static final PacketType<ClientboundStoreCookiePacket> CLIENTBOUND_STORE_COOKIE;
    public static final PacketType<ClientboundTransferPacket> CLIENTBOUND_TRANSFER;
    public static final PacketType<ClientboundUpdateTagsPacket> CLIENTBOUND_UPDATE_TAGS;
    public static final PacketType<ServerboundClientInformationPacket> SERVERBOUND_CLIENT_INFORMATION;
    public static final PacketType<ServerboundCustomPayloadPacket> SERVERBOUND_CUSTOM_PAYLOAD;
    public static final PacketType<ServerboundKeepAlivePacket> SERVERBOUND_KEEP_ALIVE;
    public static final PacketType<ServerboundPongPacket> SERVERBOUND_PONG;
    public static final PacketType<ServerboundResourcePackPacket> SERVERBOUND_RESOURCE_PACK;
    public static final PacketType<ServerboundCustomClickActionPacket> SERVERBOUND_CUSTOM_CLICK_ACTION;
    
    private static <T extends Packet<ClientCommonPacketListener>> PacketType<T> createClientbound(final String name) {
        return new PacketType<T>(PacketFlow.CLIENTBOUND, Identifier.withDefaultNamespace(name));
    }
    
    private static <T extends Packet<ServerCommonPacketListener>> PacketType<T> createServerbound(final String name) {
        return new PacketType<T>(PacketFlow.SERVERBOUND, Identifier.withDefaultNamespace(name));
    }
    
    static {
        CLIENTBOUND_CLEAR_DIALOG = createClientbound("clear_dialog");
        CLIENTBOUND_CUSTOM_PAYLOAD = createClientbound("custom_payload");
        CLIENTBOUND_CUSTOM_REPORT_DETAILS = createClientbound("custom_report_details");
        CLIENTBOUND_DISCONNECT = createClientbound("disconnect");
        CLIENTBOUND_KEEP_ALIVE = createClientbound("keep_alive");
        CLIENTBOUND_PING = createClientbound("ping");
        CLIENTBOUND_RESOURCE_PACK_POP = createClientbound("resource_pack_pop");
        CLIENTBOUND_RESOURCE_PACK_PUSH = createClientbound("resource_pack_push");
        CLIENTBOUND_SERVER_LINKS = createClientbound("server_links");
        CLIENTBOUND_SHOW_DIALOG = createClientbound("show_dialog");
        CLIENTBOUND_STORE_COOKIE = createClientbound("store_cookie");
        CLIENTBOUND_TRANSFER = createClientbound("transfer");
        CLIENTBOUND_UPDATE_TAGS = createClientbound("update_tags");
        SERVERBOUND_CLIENT_INFORMATION = createServerbound("client_information");
        SERVERBOUND_CUSTOM_PAYLOAD = createServerbound("custom_payload");
        SERVERBOUND_KEEP_ALIVE = createServerbound("keep_alive");
        SERVERBOUND_PONG = createServerbound("pong");
        SERVERBOUND_RESOURCE_PACK = createServerbound("resource_pack");
        SERVERBOUND_CUSTOM_CLICK_ACTION = createServerbound("custom_click_action");
    }
}
