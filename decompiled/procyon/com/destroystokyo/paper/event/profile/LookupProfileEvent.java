// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.profile;

import java.util.UUID;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class LookupProfileEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerProfile profile;
    
    @ApiStatus.Internal
    public LookupProfileEvent(final PlayerProfile profile) {
        super(!Bukkit.isPrimaryThread());
        this.profile = profile;
    }
    
    public String getName() {
        return Objects.requireNonNull(this.profile.getName(), "profile name");
    }
    
    public UUID getId() {
        return Objects.requireNonNull(this.profile.getId(), "profile id");
    }
    
    @Deprecated(forRemoval = true, since = "1.21.9")
    public PlayerProfile getPlayerProfile() {
        return this.profile;
    }
    
    @Override
    public HandlerList getHandlers() {
        return LookupProfileEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return LookupProfileEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
