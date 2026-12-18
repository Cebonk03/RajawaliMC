// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;

public interface Repairable extends ItemMeta
{
    boolean hasRepairCost();
    
    int getRepairCost();
    
    void setRepairCost(final int p0);
    
    @NotNull
    Repairable clone();
}
