// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Nullable;

public interface Interaction extends Entity
{
    float getInteractionWidth();
    
    void setInteractionWidth(final float p0);
    
    float getInteractionHeight();
    
    void setInteractionHeight(final float p0);
    
    boolean isResponsive();
    
    void setResponsive(final boolean p0);
    
    @Nullable
    PreviousInteraction getLastAttack();
    
    @Nullable
    PreviousInteraction getLastInteraction();
    
    public interface PreviousInteraction
    {
        @NotNull
        OfflinePlayer getPlayer();
        
        long getTimestamp();
    }
}
