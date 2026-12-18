// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;

public interface ServerLoginPacketListener extends ServerCookiePacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.LOGIN;
    }
    
    void handleHello(final ServerboundHelloPacket p0);
    
    void handleKey(final ServerboundKeyPacket p0);
    
    void handleCustomQueryPacket(final ServerboundCustomQueryAnswerPacket p0);
    
    void handleLoginAcknowledgement(final ServerboundLoginAcknowledgedPacket p0);
}
