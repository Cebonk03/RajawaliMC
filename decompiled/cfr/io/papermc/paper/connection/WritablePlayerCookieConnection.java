/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.NamespacedKey;

public interface WritablePlayerCookieConnection
extends PlayerConnection {
    public void storeCookie(NamespacedKey var1, byte[] var2);
}

