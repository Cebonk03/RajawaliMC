// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import org.bukkit.NamespacedKey;

public interface WritablePlayerCookieConnection extends PlayerConnection
{
    void storeCookie(final NamespacedKey p0, final byte[] p1);
}
