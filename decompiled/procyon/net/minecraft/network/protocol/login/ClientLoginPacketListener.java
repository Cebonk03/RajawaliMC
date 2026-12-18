// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ClientCookiePacketListener;

public interface ClientLoginPacketListener extends ClientCookiePacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.LOGIN;
    }
    
    void handleHello(final ClientboundHelloPacket p0);
    
    void handleLoginFinished(final ClientboundLoginFinishedPacket p0);
    
    void handleDisconnect(final ClientboundLoginDisconnectPacket p0);
    
    void handleCompression(final ClientboundLoginCompressionPacket p0);
    
    void handleCustomQuery(final ClientboundCustomQueryPacket p0);
}
