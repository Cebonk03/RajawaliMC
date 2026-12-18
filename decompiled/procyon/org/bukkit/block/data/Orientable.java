// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Axis;

public interface Orientable extends BlockData
{
    @NotNull
    Axis getAxis();
    
    void setAxis(@NotNull final Axis p0);
    
    @NotNull
    Set<Axis> getAxes();
}
