// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.ping.ServerPingPacketListener;
import net.minecraft.network.protocol.game.ServerPacketListener;

public interface ServerStatusPacketListener extends ServerPacketListener, ServerPingPacketListener
{
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.STATUS;
    }
    
    void handleStatusRequest(final ServerboundStatusRequestPacket p0);
}
