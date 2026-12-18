// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface Bat extends Ambient
{
    boolean isAwake();
    
    void setAwake(final boolean p0);
    
    @Nullable
    Location getTargetLocation();
    
    void setTargetLocation(@Nullable final Location p0);
}
