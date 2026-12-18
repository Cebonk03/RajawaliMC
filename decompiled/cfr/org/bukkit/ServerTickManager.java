/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface ServerTickManager {
    public boolean isRunningNormally();

    public boolean isStepping();

    public boolean isSprinting();

    public boolean isFrozen();

    public float getTickRate();

    public void setTickRate(float var1);

    public void setFrozen(boolean var1);

    public boolean stepGameIfFrozen(int var1);

    public boolean stopStepping();

    public boolean requestGameToSprint(int var1);

    public boolean stopSprinting();

    public boolean isFrozen(@NotNull Entity var1);

    public int getFrozenTicksToRun();
}

