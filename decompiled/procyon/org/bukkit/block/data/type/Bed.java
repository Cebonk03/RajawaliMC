// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Directional;

public interface Bed extends Directional
{
    @NotNull
    Part getPart();
    
    void setPart(@NotNull final Part p0);
    
    boolean isOccupied();
    
    void setOccupied(final boolean p0);
    
    public enum Part
    {
        HEAD, 
        FOOT;
    }
}
