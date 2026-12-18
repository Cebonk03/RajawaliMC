// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.profile;

import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@Deprecated(since = "1.18.1")
public interface PlayerProfile extends Cloneable, ConfigurationSerializable
{
    @Deprecated(since = "1.18.1")
    @Nullable
    UUID getUniqueId();
    
    @Nullable
    String getName();
    
    @NotNull
    PlayerTextures getTextures();
    
    void setTextures(@Nullable final PlayerTextures p0);
    
    boolean isComplete();
    
    @NotNull
    CompletableFuture<? extends PlayerProfile> update();
    
    @NotNull
    PlayerProfile clone();
}
