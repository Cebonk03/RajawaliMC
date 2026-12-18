/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import io.papermc.paper.event.player.PlayerPickItemEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerPickEntityEvent
extends PlayerPickItemEvent {
    private final Entity entity;
    private static transient /* synthetic */ String ZQGnItNmGB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerPickEntityEvent(Player player, Entity entity, boolean includeData, int targetSlot, int sourceSlot) {
        super(player, includeData, targetSlot, sourceSlot);
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }
}

