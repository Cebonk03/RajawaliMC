// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface FlowerBed extends Directional
{
    int getFlowerAmount();
    
    void setFlowerAmount(final int p0);
    
    int getMinimumFlowerAmount();
    
    int getMaximumFlowerAmount();
}
