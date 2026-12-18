/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import com.destroystokyo.paper.event.entity.SlimePathfindEvent;
import org.bukkit.entity.Slime;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeChangeDirectionEvent
extends SlimePathfindEvent {
    private float yaw;
    private static transient /* synthetic */ String BLnJwjmCOs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public SlimeChangeDirectionEvent(Slime slime, float yaw) {
        super(slime);
        this.yaw = yaw;
    }

    public float getNewYaw() {
        return this.yaw;
    }

    public void setNewYaw(float yaw) {
        this.yaw = yaw;
    }
}

