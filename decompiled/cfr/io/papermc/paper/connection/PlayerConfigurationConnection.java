/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.connection.PlayerCommonConnection;
import net.kyori.adventure.audience.Audience;

public interface PlayerConfigurationConnection
extends PlayerCommonConnection {
    public Audience getAudience();

    public PlayerProfile getProfile();

    public void clearChat();

    public void completeReconfiguration();
}

