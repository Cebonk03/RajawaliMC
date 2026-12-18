/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import com.destroystokyo.paper.event.entity.SlimePathfindEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Slime;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeTargetLivingEntityEvent
extends SlimePathfindEvent {
    private final LivingEntity target;
    private static transient /* synthetic */ String eZwnvbTuug = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public SlimeTargetLivingEntityEvent(Slime slime, LivingEntity target) {
        super(slime);
        this.target = target;
    }

    public LivingEntity getTarget() {
        return this.target;
    }
}

