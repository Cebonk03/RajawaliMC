/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.connection.ReadablePlayerCookieConnection;
import org.jspecify.annotations.Nullable;

public interface PlayerLoginConnection
extends ReadablePlayerCookieConnection {
    public @Nullable PlayerProfile getAuthenticatedProfile();

    public @Nullable PlayerProfile getUnsafeProfile();
}

