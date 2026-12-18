/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import io.papermc.paper.connection.PlayerConnection;
import java.util.concurrent.CompletableFuture;
import org.bukkit.NamespacedKey;

public interface ReadablePlayerCookieConnection
extends PlayerConnection {
    public CompletableFuture<byte[]> retrieveCookie(NamespacedKey var1);
}

