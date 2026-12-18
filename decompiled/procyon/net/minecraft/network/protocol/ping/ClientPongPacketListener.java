// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;

public interface ClientPongPacketListener extends PacketListener
{
    void handlePongResponse(final ClientboundPongResponsePacket p0);
}
