// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;

public interface Vehicle extends Entity
{
    @NotNull
    Vector getVelocity();
    
    void setVelocity(@NotNull final Vector p0);
}
