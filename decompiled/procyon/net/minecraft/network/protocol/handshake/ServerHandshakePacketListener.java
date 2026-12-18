// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.game.ServerPacketListener;

public interface ServerHandshakePacketListener extends ServerPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.HANDSHAKING;
    }
    
    void handleIntention(final ClientIntentionPacket p0);
}
