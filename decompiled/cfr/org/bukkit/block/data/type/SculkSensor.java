/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.Waterlogged;
import org.jetbrains.annotations.NotNull;

public interface SculkSensor
extends AnaloguePowerable,
Waterlogged {
    @Deprecated
    @NotNull
    default public Phase getPhase() {
        return this.getSculkSensorPhase();
    }

    @Deprecated
    default public void setPhase(@NotNull Phase phase) {
        this.setSculkSensorPhase(phase);
    }

    @NotNull
    public Phase getSculkSensorPhase();

    public void setSculkSensorPhase(@NotNull Phase var1);

    public static enum Phase {
        INACTIVE,
        ACTIVE,
        COOLDOWN;

    }
}

