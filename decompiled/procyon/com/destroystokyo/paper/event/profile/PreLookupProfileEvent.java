// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.profile;

import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import java.util.HashSet;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.Set;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class PreLookupProfileEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final String name;
    private UUID uuid;
    private Set<ProfileProperty> properties;
    
    @ApiStatus.Internal
    public PreLookupProfileEvent(final String name) {
        super(!Bukkit.isPrimaryThread());
        this.properties = new HashSet<ProfileProperty>();
        this.name = name;
    }
    
    public String getName() {
        return this.name;
    }
    
    public UUID getUUID() {
        return this.uuid;
    }
    
    public void setUUID(final UUID uuid) {
        this.uuid = uuid;
    }
    
    @Deprecated(forRemoval = true, since = "1.21.9")
    public Set<ProfileProperty> getProfileProperties() {
        return this.properties;
    }
    
    @Deprecated(forRemoval = true, since = "1.21.9")
    public void setProfileProperties(final Set<ProfileProperty> properties) {
        (this.properties = new HashSet<ProfileProperty>()).addAll(properties);
    }
    
    @Deprecated(forRemoval = true, since = "1.21.9")
    public void addProfileProperties(final Set<ProfileProperty> properties) {
        this.properties.addAll(properties);
    }
    
    @Override
    public HandlerList getHandlers() {
        return PreLookupProfileEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PreLookupProfileEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
