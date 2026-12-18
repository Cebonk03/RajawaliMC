// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Fox extends Animals, Sittable
{
    @NotNull
    Type getFoxType();
    
    void setFoxType(@NotNull final Type p0);
    
    boolean isCrouching();
    
    void setCrouching(final boolean p0);
    
    void setSleeping(final boolean p0);
    
    @Nullable
    AnimalTamer getFirstTrustedPlayer();
    
    void setFirstTrustedPlayer(@Nullable final AnimalTamer p0);
    
    @Nullable
    AnimalTamer getSecondTrustedPlayer();
    
    void setSecondTrustedPlayer(@Nullable final AnimalTamer p0);
    
    boolean isFaceplanted();
    
    void setInterested(final boolean p0);
    
    boolean isInterested();
    
    void setLeaping(final boolean p0);
    
    boolean isLeaping();
    
    void setDefending(final boolean p0);
    
    boolean isDefending();
    
    void setFaceplanted(final boolean p0);
    
    public enum Type
    {
        RED, 
        SNOW;
    }
}
