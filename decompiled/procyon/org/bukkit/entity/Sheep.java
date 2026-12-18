// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.material.Colorable;

public interface Sheep extends Animals, Colorable, Shearable, io.papermc.paper.entity.Shearable
{
    boolean isSheared();
    
    void setSheared(final boolean p0);
}
