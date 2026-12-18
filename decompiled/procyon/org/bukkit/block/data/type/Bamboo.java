// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Ageable;

public interface Bamboo extends Ageable, Sapling
{
    @NotNull
    Leaves getLeaves();
    
    void setLeaves(@NotNull final Leaves p0);
    
    public enum Leaves
    {
        NONE, 
        SMALL, 
        LARGE;
    }
}
