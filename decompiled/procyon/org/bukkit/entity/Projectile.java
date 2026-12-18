// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.projectiles.ProjectileSource;

public interface Projectile extends Entity
{
    @Nullable
    ProjectileSource getShooter();
    
    void setShooter(@Nullable final ProjectileSource p0);
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    boolean doesBounce();
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    void setBounce(final boolean p0);
    
    boolean hasLeftShooter();
    
    void setHasLeftShooter(final boolean p0);
    
    boolean hasBeenShot();
    
    void setHasBeenShot(final boolean p0);
    
    boolean canHitEntity(@NotNull final Entity p0);
    
    void hitEntity(@NotNull final Entity p0);
    
    void hitEntity(@NotNull final Entity p0, @NotNull final Vector p1);
    
    @Nullable
    UUID getOwnerUniqueId();
}
