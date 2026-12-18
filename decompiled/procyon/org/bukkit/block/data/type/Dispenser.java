// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface Dispenser extends Directional
{
    boolean isTriggered();
    
    void setTriggered(final boolean p0);
}
