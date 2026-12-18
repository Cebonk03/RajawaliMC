// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;

public interface Fireball extends Projectile, Explosive
{
    void setDirection(@NotNull final Vector p0);
    
    @Deprecated(since = "1.20.6")
    @NotNull
    Vector getDirection();
    
    void setAcceleration(@NotNull final Vector p0);
    
    @NotNull
    Vector getAcceleration();
    
    @Deprecated
    void setPower(@NotNull final Vector p0);
    
    @Deprecated
    @NotNull
    Vector getPower();
}
