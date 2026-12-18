// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public interface Phantom extends Flying, Enemy
{
    int getSize();
    
    void setSize(final int p0);
    
    @Nullable
    UUID getSpawningEntity();
    
    boolean shouldBurnInDay();
    
    void setShouldBurnInDay(final boolean p0);
    
    @Nullable
    Location getAnchorLocation();
    
    void setAnchorLocation(@Nullable final Location p0);
}
