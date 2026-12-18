// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.profile;

import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class PreFillProfileEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerProfile profile;
    
    @ApiStatus.Internal
    public PreFillProfileEvent(final PlayerProfile profile) {
        super(!Bukkit.isPrimaryThread());
        this.profile = profile;
    }
    
    public PlayerProfile getPlayerProfile() {
        return this.profile;
    }
    
    public void setProperties(final Collection<ProfileProperty> properties) {
        this.profile.setProperties(properties);
    }
    
    @Override
    public HandlerList getHandlers() {
        return PreFillProfileEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PreFillProfileEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
