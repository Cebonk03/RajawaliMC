// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Creaking extends Monster
{
    Location getHome();
    
    void activate(final Player p0);
    
    void deactivate();
    
    boolean isActive();
}
