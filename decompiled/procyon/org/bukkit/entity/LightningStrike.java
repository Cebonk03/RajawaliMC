// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface LightningStrike extends Entity
{
    boolean isEffect();
    
    @Deprecated
    int getFlashes();
    
    @Deprecated
    void setFlashes(final int p0);
    
    int getLifeTicks();
    
    void setLifeTicks(final int p0);
    
    @Nullable
    Player getCausingPlayer();
    
    void setCausingPlayer(@Nullable final Player p0);
    
    @Deprecated(forRemoval = true)
    @NotNull
    Spigot spigot();
    
    int getFlashCount();
    
    void setFlashCount(final int p0);
    
    @Nullable
    Entity getCausingEntity();
    
    @Deprecated(forRemoval = true)
    public static class Spigot extends Entity.Spigot
    {
        @Deprecated(since = "1.20.4", forRemoval = true)
        public boolean isSilent() {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}
