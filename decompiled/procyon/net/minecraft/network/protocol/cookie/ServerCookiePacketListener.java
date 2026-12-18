// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.cookie;

import net.minecraft.network.protocol.game.ServerPacketListener;

public interface ServerCookiePacketListener extends ServerPacketListener
{
    void handleCookieResponse(final ServerboundCookieResponsePacket p0);
}
