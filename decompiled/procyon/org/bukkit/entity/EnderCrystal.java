// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface EnderCrystal extends Entity
{
    boolean isShowingBottom();
    
    void setShowingBottom(final boolean p0);
    
    @Nullable
    Location getBeamTarget();
    
    void setBeamTarget(@Nullable final Location p0);
}
