// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Directional;

public interface Vault extends Directional
{
    @NotNull
    State getVaultState();
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    default State getTrialSpawnerState() {
        return this.getVaultState();
    }
    
    void setVaultState(@NotNull final State p0);
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    default void setTrialSpawnerState(@NotNull final State state) {
        this.setVaultState(state);
    }
    
    boolean isOminous();
    
    void setOminous(final boolean p0);
    
    public enum State
    {
        INACTIVE, 
        ACTIVE, 
        UNLOCKING, 
        EJECTING;
    }
}
