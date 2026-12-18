// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Bisected;

public interface Door extends Bisected, Directional, Openable, Powerable
{
    @NotNull
    Hinge getHinge();
    
    void setHinge(@NotNull final Hinge p0);
    
    public enum Hinge
    {
        LEFT, 
        RIGHT;
    }
}
