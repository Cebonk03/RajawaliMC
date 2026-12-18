/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import io.papermc.paper.connection.PlayerCommonConnection;
import org.bukkit.entity.Player;

public interface PlayerGameConnection
extends PlayerCommonConnection {
    public void reenterConfiguration();

    public Player getPlayer();
}

