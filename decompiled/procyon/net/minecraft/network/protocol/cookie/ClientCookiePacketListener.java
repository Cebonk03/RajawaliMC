// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.cookie;

import net.minecraft.network.ClientboundPacketListener;

public interface ClientCookiePacketListener extends ClientboundPacketListener
{
    void handleRequestCookie(final ClientboundCookieRequestPacket p0);
}
