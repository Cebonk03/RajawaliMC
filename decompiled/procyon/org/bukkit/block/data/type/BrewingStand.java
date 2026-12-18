// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import java.util.Set;
import org.bukkit.block.data.BlockData;

public interface BrewingStand extends BlockData
{
    boolean hasBottle(final int p0);
    
    void setBottle(final int p0, final boolean p1);
    
    @NotNull
    Set<Integer> getBottles();
    
    int getMaximumBottles();
}
