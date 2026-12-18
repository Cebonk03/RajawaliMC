// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.protocol.cookie.ClientCookiePacketListener;

public interface ClientCommonPacketListener extends ClientCookiePacketListener
{
    void handleKeepAlive(final ClientboundKeepAlivePacket p0);
    
    void handlePing(final ClientboundPingPacket p0);
    
    void handleCustomPayload(final ClientboundCustomPayloadPacket p0);
    
    void handleDisconnect(final ClientboundDisconnectPacket p0);
    
    void handleResourcePackPush(final ClientboundResourcePackPushPacket p0);
    
    void handleResourcePackPop(final ClientboundResourcePackPopPacket p0);
    
    void handleUpdateTags(final ClientboundUpdateTagsPacket p0);
    
    void handleStoreCookie(final ClientboundStoreCookiePacket p0);
    
    void handleTransfer(final ClientboundTransferPacket p0);
    
    void handleCustomReportDetails(final ClientboundCustomReportDetailsPacket p0);
    
    void handleServerLinks(final ClientboundServerLinksPacket p0);
    
    void handleClearDialog(final ClientboundClearDialogPacket p0);
    
    void handleShowDialog(final ClientboundShowDialogPacket p0);
}
