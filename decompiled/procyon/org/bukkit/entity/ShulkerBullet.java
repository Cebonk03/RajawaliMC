// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

public interface ShulkerBullet extends Projectile
{
    @Nullable
    Entity getTarget();
    
    void setTarget(@Nullable final Entity p0);
    
    @NotNull
    Vector getTargetDelta();
    
    void setTargetDelta(@NotNull final Vector p0);
    
    @Nullable
    BlockFace getCurrentMovementDirection();
    
    void setCurrentMovementDirection(@Nullable final BlockFace p0);
    
    int getFlightSteps();
    
    void setFlightSteps(final int p0);
}
