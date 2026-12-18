// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.inventory.meta;

import org.bukkit.inventory.meta.ItemMeta;

public interface ArmorStandMeta extends ItemMeta
{
    boolean isInvisible();
    
    boolean hasNoBasePlate();
    
    boolean shouldShowArms();
    
    boolean isSmall();
    
    boolean isMarker();
    
    void setInvisible(final boolean p0);
    
    void setNoBasePlate(final boolean p0);
    
    void setShowArms(final boolean p0);
    
    void setSmall(final boolean p0);
    
    void setMarker(final boolean p0);
}
