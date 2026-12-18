/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;
import org.jetbrains.annotations.NotNull;

public interface Vault
extends Directional {
    @NotNull
    public State getVaultState();

    @Deprecated(since="1.21.3", forRemoval=true)
    @NotNull
    default public State getTrialSpawnerState() {
        return this.getVaultState();
    }

    public void setVaultState(@NotNull State var1);

    @Deprecated(since="1.21.3", forRemoval=true)
    default public void setTrialSpawnerState(@NotNull State state) {
        this.setVaultState(state);
    }

    public boolean isOminous();

    public void setOminous(boolean var1);

    public static enum State {
        INACTIVE,
        ACTIVE,
        UNLOCKING,
        EJECTING;

    }
}

