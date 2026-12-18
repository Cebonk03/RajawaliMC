// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Orientable;

public interface CreakingHeart extends Orientable
{
    @Deprecated(since = "1.21.5", forRemoval = true)
    default boolean isActive() {
        return this.getCreakingHeartState() != State.UPROOTED;
    }
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    default void setActive(final boolean active) {
        this.setCreakingHeartState(active ? State.AWAKE : State.UPROOTED);
    }
    
    @NotNull
    State getCreakingHeartState();
    
    void setCreakingHeartState(@NotNull final State p0);
    
    boolean isNatural();
    
    void setNatural(final boolean p0);
    
    public enum State
    {
        UPROOTED, 
        DORMANT, 
        AWAKE;
    }
}
