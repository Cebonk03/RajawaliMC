// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface Hopper extends Directional
{
    boolean isEnabled();
    
    void setEnabled(final boolean p0);
}
