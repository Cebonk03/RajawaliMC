// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;

public class ProjectileLaunchEvent extends EntitySpawnEvent implements Cancellable
{
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ProjectileLaunchEvent(@NotNull final Entity entity) {
        super(entity);
    }
    
    @NotNull
    @Override
    public Projectile getEntity() {
        return (Projectile)this.entity;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}
