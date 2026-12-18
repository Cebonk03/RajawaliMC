// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface EndGateway extends TileState
{
    @Nullable
    Location getExitLocation();
    
    void setExitLocation(@Nullable final Location p0);
    
    boolean isExactTeleport();
    
    void setExactTeleport(final boolean p0);
    
    long getAge();
    
    void setAge(final long p0);
}
