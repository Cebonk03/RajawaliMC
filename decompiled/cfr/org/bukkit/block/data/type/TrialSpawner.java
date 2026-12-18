/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

public interface TrialSpawner
extends BlockData {
    @NotNull
    public State getTrialSpawnerState();

    public void setTrialSpawnerState(@NotNull State var1);

    public boolean isOminous();

    public void setOminous(boolean var1);

    public static enum State {
        INACTIVE,
        WAITING_FOR_PLAYERS,
        ACTIVE,
        WAITING_FOR_REWARD_EJECTION,
        EJECTING_REWARD,
        COOLDOWN;

    }
}

