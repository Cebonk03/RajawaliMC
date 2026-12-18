// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Warden extends Monster
{
    int getAnger();
    
    int getAnger(@NotNull final Entity p0);
    
    int getHighestAnger();
    
    void increaseAnger(@NotNull final Entity p0, final int p1);
    
    void setAnger(@NotNull final Entity p0, final int p1);
    
    void clearAnger(@NotNull final Entity p0);
    
    @Nullable
    LivingEntity getEntityAngryAt();
    
    void setDisturbanceLocation(@NotNull final Location p0);
    
    @NotNull
    AngerLevel getAngerLevel();
    
    void setCanApplyDarkness(final boolean p0);
    
    boolean canApplyDarkness();
    
    public enum AngerLevel
    {
        CALM, 
        AGITATED, 
        ANGRY;
    }
}
