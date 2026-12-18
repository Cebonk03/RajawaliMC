// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;

public interface ServerPingPacketListener extends PacketListener
{
    void handlePingRequest(final ServerboundPingRequestPacket p0);
}
