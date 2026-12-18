/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import io.papermc.paper.event.entity.EntityDyeEvent;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SheepDyeWoolEvent
extends EntityDyeEvent {
    private static transient /* synthetic */ String dBYkAadlHW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.17.1", forRemoval=true)
    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull Sheep sheep, @NotNull DyeColor color) {
        this(sheep, color, null);
    }

    @ApiStatus.Internal
    public SheepDyeWoolEvent(@NotNull Sheep sheep, @NotNull DyeColor color, @Nullable Player player) {
        super(sheep, color, player);
    }

    @Override
    @NotNull
    public Sheep getEntity() {
        return (Sheep)this.entity;
    }
}

