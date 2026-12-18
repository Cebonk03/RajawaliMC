// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.AnaloguePowerable;

public interface DaylightDetector extends AnaloguePowerable
{
    boolean isInverted();
    
    void setInverted(final boolean p0);
}
