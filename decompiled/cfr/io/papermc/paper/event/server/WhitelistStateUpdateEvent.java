/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.server;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class WhitelistStateUpdateEvent
extends Event
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final PlayerProfile playerProfile;
    private final WhitelistStatus status;
    private boolean cancelled;
    private static transient /* synthetic */ String WqwvzsDVBX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public WhitelistStateUpdateEvent(PlayerProfile playerProfile, WhitelistStatus status) {
        this.playerProfile = playerProfile;
        this.status = status;
    }

    public OfflinePlayer getPlayer() {
        return Bukkit.getOfflinePlayer(this.playerProfile.getId());
    }

    public PlayerProfile getPlayerProfile() {
        return this.playerProfile;
    }

    public WhitelistStatus getStatus() {
        return this.status;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public static enum WhitelistStatus {
        ADDED,
        REMOVED;

    }
}

