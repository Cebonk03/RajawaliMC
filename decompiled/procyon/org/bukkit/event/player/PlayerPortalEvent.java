// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import io.papermc.paper.entity.TeleportFlag;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class PlayerPortalEvent extends PlayerTeleportEvent
{
    private static final HandlerList HANDLER_LIST;
    private int searchRadius;
    private boolean canCreatePortal;
    private int creationRadius;
    
    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to) {
        super(player, from, to);
        this.searchRadius = 128;
        this.canCreatePortal = true;
        this.creationRadius = 16;
    }
    
    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to, @NotNull final TeleportCause cause) {
        super(player, from, to, cause);
        this.searchRadius = 128;
        this.canCreatePortal = true;
        this.creationRadius = 16;
    }
    
    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to, @NotNull final TeleportCause cause, final int searchRadius, final boolean canCreatePortal, final int creationRadius) {
        super(player, from, to, cause);
        this.searchRadius = 128;
        this.canCreatePortal = true;
        this.creationRadius = 16;
        this.searchRadius = searchRadius;
        this.canCreatePortal = canCreatePortal;
        this.creationRadius = creationRadius;
    }
    
    @NotNull
    @Override
    public Location getTo() {
        return super.getTo();
    }
    
    @Override
    public void setTo(@NotNull final Location to) {
        super.setTo(to);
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
    
    @Deprecated(forRemoval = true)
    @Override
    public boolean willDismountPlayer() {
        return super.willDismountPlayer();
    }
    
    @Deprecated(forRemoval = true)
    @NotNull
    @Override
    public Set<TeleportFlag.Relative> getRelativeTeleportationFlags() {
        return super.getRelativeTeleportationFlags();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerPortalEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerPortalEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
