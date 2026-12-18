// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import java.util.concurrent.CompletableFuture;
import org.bukkit.NamespacedKey;

public interface ReadablePlayerCookieConnection extends PlayerConnection
{
    CompletableFuture<byte[]> retrieveCookie(final NamespacedKey p0);
}
