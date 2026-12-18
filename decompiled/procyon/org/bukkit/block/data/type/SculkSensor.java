// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.AnaloguePowerable;

public interface SculkSensor extends AnaloguePowerable, Waterlogged
{
    @Deprecated
    @NotNull
    default Phase getPhase() {
        return this.getSculkSensorPhase();
    }
    
    @Deprecated
    default void setPhase(@NotNull final Phase phase) {
        this.setSculkSensorPhase(phase);
    }
    
    @NotNull
    Phase getSculkSensorPhase();
    
    void setSculkSensorPhase(@NotNull final Phase p0);
    
    public enum Phase
    {
        INACTIVE, 
        ACTIVE, 
        COOLDOWN;
    }
}
