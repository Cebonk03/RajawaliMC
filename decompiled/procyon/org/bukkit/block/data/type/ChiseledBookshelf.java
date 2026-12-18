// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import java.util.Set;
import org.bukkit.block.data.Directional;

public interface ChiseledBookshelf extends Directional
{
    boolean isSlotOccupied(final int p0);
    
    void setSlotOccupied(final int p0, final boolean p1);
    
    @NotNull
    Set<Integer> getOccupiedSlots();
    
    int getMaximumOccupiedSlots();
}
