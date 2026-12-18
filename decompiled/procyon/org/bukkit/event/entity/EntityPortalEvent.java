// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.PortalType;
import org.bukkit.event.HandlerList;

public class EntityPortalEvent extends EntityTeleportEvent
{
    private static final HandlerList HANDLER_LIST;
    private final PortalType type;
    private int searchRadius;
    private boolean canCreatePortal;
    private int creationRadius;
    
    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull final Entity entity, @NotNull final Location from, @Nullable final Location to) {
        this(entity, from, to, 128);
    }
    
    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull final Entity entity, @NotNull final Location from, @Nullable final Location to, final int searchRadius) {
        super(entity, from, to);
        this.searchRadius = 128;
        this.canCreatePortal = true;
        this.creationRadius = 16;
        this.searchRadius = searchRadius;
        this.type = PortalType.CUSTOM;
    }
    
    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull final Entity entity, @NotNull final Location from, @Nullable final Location to, final int searchRadius, final boolean canCreatePortal, final int creationRadius) {
        this(entity, from, to, searchRadius, canCreatePortal, creationRadius, PortalType.CUSTOM);
    }
    
    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull final Entity entity, @NotNull final Location from, @Nullable final Location to, final int searchRadius, final boolean canCreatePortal, final int creationRadius, @NotNull final PortalType portalType) {
        super(entity, from, to);
        this.searchRadius = 128;
        this.canCreatePortal = true;
        this.creationRadius = 16;
        this.type = portalType;
        this.searchRadius = searchRadius;
        this.canCreatePortal = canCreatePortal;
        this.creationRadius = creationRadius;
    }
    
    @Nullable
    @Override
    public Location getTo() {
        return super.getTo();
    }
    
    @Override
    public void setTo(@Nullable final Location to) {
        super.setTo(to);
    }
    
    @NotNull
    public PortalType getPortalType() {
        return this.type;
    }
    
    public void setSearchRadius(final int searchRadius) {
        this.searchRadius = searchRadius;
    }
    
    public int getSearchRadius() {
        return this.searchRadius;
    }
    
    public boolean getCanCreatePortal() {
        return this.canCreatePortal;
    }
    
    public void setCanCreatePortal(final boolean canCreatePortal) {
        this.canCreatePortal = canCreatePortal;
    }
    
    public void setCreationRadius(final int creationRadius) {
        this.creationRadius = creationRadius;
    }
    
    public int getCreationRadius() {
        return this.creationRadius;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityPortalEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityPortalEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
