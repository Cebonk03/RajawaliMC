// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;

public interface Turtle extends Animals
{
    boolean hasEgg();
    
    boolean isLayingEgg();
    
    @NotNull
    Location getHome();
    
    void setHome(@NotNull final Location p0);
    
    boolean isGoingHome();
    
    @Deprecated(since = "1.21.4")
    default boolean isDigging() {
        return this.isLayingEgg();
    }
    
    void setHasEgg(final boolean p0);
}
