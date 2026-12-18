// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

public interface Steerable extends Animals
{
    boolean hasSaddle();
    
    void setSaddle(final boolean p0);
    
    int getBoostTicks();
    
    void setBoostTicks(final int p0);
    
    int getCurrentBoostTicks();
    
    void setCurrentBoostTicks(final int p0);
    
    @NotNull
    Material getSteerMaterial();
}
