/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.raid;

import java.util.Collections;
import java.util.List;
import org.bukkit.Raid;
import org.bukkit.World;
import org.bukkit.entity.Raider;
import org.bukkit.event.HandlerList;
import org.bukkit.event.raid.RaidEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

public class RaidSpawnWaveEvent
extends RaidEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final List<Raider> raiders;
    private final Raider leader;
    private static transient /* synthetic */ String LYkUTZKGFq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public RaidSpawnWaveEvent(@NotNull Raid raid, @NotNull World world, @NotNull Raider leader, @NotNull List<Raider> raiders) {
        super(raid, world);
        this.raiders = raiders;
        this.leader = leader;
    }

    @NotNull
    public @Unmodifiable List<Raider> getRaiders() {
        return Collections.unmodifiableList(this.raiders);
    }

    @NotNull
    public Raider getPatrolLeader() {
        return this.leader;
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

