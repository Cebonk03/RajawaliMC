// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import io.papermc.paper.entity.Shearable;
import com.destroystokyo.paper.entity.RangedEntity;

public interface Snowman extends Golem, RangedEntity, Shearable
{
    boolean isDerp();
    
    void setDerp(final boolean p0);
}
