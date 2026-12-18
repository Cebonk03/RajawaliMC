/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import io.papermc.paper.entity.TeleportFlag;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerPortalEvent
extends PlayerTeleportEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private int searchRadius = 128;
    private boolean canCreatePortal = true;
    private int creationRadius = 16;
    private static transient /* synthetic */ String sbpbnQFsuj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull Player player, @NotNull Location from, @Nullable Location to) {
        super(player, from, to);
    }

    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull Player player, @NotNull Location from, @Nullable Location to, @NotNull PlayerTeleportEvent.TeleportCause cause) {
        super(player, from, to, cause);
    }

    @ApiStatus.Internal
    public PlayerPortalEvent(@NotNull Player player, @NotNull Location from, @Nullable Location to, @NotNull PlayerTeleportEvent.TeleportCause cause, int searchRadius, boolean canCreatePortal, int creationRadius) {
        super(player, from, to, cause);
        this.searchRadius = searchRadius;
        this.canCreatePortal = canCreatePortal;
        this.creationRadius = creationRadius;
    }

    @Override
    @NotNull
    public Location getTo() {
        return super.getTo();
    }

    @Override
    public void setTo(@NotNull Location to) {
        super.setTo(to);
    }

    public void setSearchRadius(int searchRadius) {
        this.searchRadius = searchRadius;
    }

    public int getSearchRadius() {
        return this.searchRadius;
    }

    public boolean getCanCreatePortal() {
        return this.canCreatePortal;
    }

    public void setCanCreatePortal(boolean canCreatePortal) {
        this.canCreatePortal = canCreatePortal;
    }

    public void setCreationRadius(int creationRadius) {
        this.creationRadius = creationRadius;
    }

    public int getCreationRadius() {
        return this.creationRadius;
    }

    @Override
    @Deprecated(forRemoval=true)
    public boolean willDismountPlayer() {
        return super.willDismountPlayer();
    }

    @Override
    @Deprecated(forRemoval=true)
    @NotNull
    public Set<TeleportFlag.Relative> getRelativeTeleportationFlags() {
        return super.getRelativeTeleportationFlags();
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

