// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;

public interface ServerCommonPacketListener extends ServerCookiePacketListener
{
    void handleKeepAlive(final ServerboundKeepAlivePacket p0);
    
    void handlePong(final ServerboundPongPacket p0);
    
    void handleCustomPayload(final ServerboundCustomPayloadPacket p0);
    
    void handleResourcePackResponse(final ServerboundResourcePackPacket p0);
    
    void handleClientInformation(final ServerboundClientInformationPacket p0);
    
    void handleCustomClickAction(final ServerboundCustomClickActionPacket p0);
}
