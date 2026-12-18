// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;

public interface TrialSpawner extends BlockData
{
    @NotNull
    State getTrialSpawnerState();
    
    void setTrialSpawnerState(@NotNull final State p0);
    
    boolean isOminous();
    
    void setOminous(final boolean p0);
    
    public enum State
    {
        INACTIVE, 
        WAITING_FOR_PLAYERS, 
        ACTIVE, 
        WAITING_FOR_REWARD_EJECTION, 
        EJECTING_REWARD, 
        COOLDOWN;
    }
}
