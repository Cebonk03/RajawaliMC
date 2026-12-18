/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.profile;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(since="1.18.1")
public interface PlayerProfile
extends Cloneable,
ConfigurationSerializable {
    @Deprecated(since="1.18.1")
    @Nullable
    public UUID getUniqueId();

    @Nullable
    public String getName();

    @NotNull
    public PlayerTextures getTextures();

    public void setTextures(@Nullable PlayerTextures var1);

    public boolean isComplete();

    @NotNull
    public CompletableFuture<? extends PlayerProfile> update();

    @NotNull
    public PlayerProfile clone();
}

