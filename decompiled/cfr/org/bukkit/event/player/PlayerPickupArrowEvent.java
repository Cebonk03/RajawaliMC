/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerPickupArrowEvent
extends PlayerPickupItemEvent {
    private final AbstractArrow arrow;
    private static transient /* synthetic */ String YiaSDMejwe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerPickupArrowEvent(@NotNull Player player, @NotNull Item item, @NotNull AbstractArrow arrow) {
        super(player, item, 0);
        this.arrow = arrow;
    }

    @NotNull
    public AbstractArrow getArrow() {
        return this.arrow;
    }
}

