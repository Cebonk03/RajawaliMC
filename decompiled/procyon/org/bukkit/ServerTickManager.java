// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;

public interface ServerTickManager
{
    boolean isRunningNormally();
    
    boolean isStepping();
    
    boolean isSprinting();
    
    boolean isFrozen();
    
    float getTickRate();
    
    void setTickRate(final float p0);
    
    void setFrozen(final boolean p0);
    
    boolean stepGameIfFrozen(final int p0);
    
    boolean stopStepping();
    
    boolean requestGameToSprint(final int p0);
    
    boolean stopSprinting();
    
    boolean isFrozen(@NotNull final Entity p0);
    
    int getFrozenTicksToRun();
}
