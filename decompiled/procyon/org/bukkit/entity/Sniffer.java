// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import java.util.Collection;

public interface Sniffer extends Animals
{
    @NotNull
    Collection<Location> getExploredLocations();
    
    void removeExploredLocation(@NotNull final Location p0);
    
    void addExploredLocation(@NotNull final Location p0);
    
    @NotNull
    State getState();
    
    void setState(@NotNull final State p0);
    
    @Nullable
    Location findPossibleDigLocation();
    
    boolean canDig();
    
    void setForceDig(final boolean p0);
    
    public enum State
    {
        IDLING, 
        FEELING_HAPPY, 
        SCENTING, 
        SNIFFING, 
        SEARCHING, 
        DIGGING, 
        RISING;
    }
}
