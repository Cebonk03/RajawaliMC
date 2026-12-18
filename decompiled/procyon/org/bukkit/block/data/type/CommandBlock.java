// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Directional;

public interface CommandBlock extends Directional
{
    boolean isConditional();
    
    void setConditional(final boolean p0);
}
