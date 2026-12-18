/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.Orientable;
import org.jetbrains.annotations.NotNull;

public interface CreakingHeart
extends Orientable {
    @Deprecated(since="1.21.5", forRemoval=true)
    default public boolean isActive() {
        return this.getCreakingHeartState() != State.UPROOTED;
    }

    @Deprecated(since="1.21.5", forRemoval=true)
    default public void setActive(boolean active) {
        this.setCreakingHeartState(active ? State.AWAKE : State.UPROOTED);
    }

    @NotNull
    public State getCreakingHeartState();

    public void setCreakingHeartState(@NotNull State var1);

    public boolean isNatural();

    public void setNatural(boolean var1);

    public static enum State {
        UPROOTED,
        DORMANT,
        AWAKE;

    }
}

