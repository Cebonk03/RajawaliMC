// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface CompassMeta extends ItemMeta
{
    boolean hasLodestone();
    
    @Nullable
    Location getLodestone();
    
    void setLodestone(@Nullable final Location p0);
    
    boolean isLodestoneTracked();
    
    void setLodestoneTracked(final boolean p0);
    
    boolean isLodestoneCompass();
    
    void clearLodestone();
    
    CompassMeta clone();
}
