// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.Event;

public abstract class EntityEvent extends Event
{
    protected Entity entity;
    
    protected EntityEvent(@NotNull final Entity entity) {
        this.entity = entity;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public EntityType getEntityType() {
        return this.entity.getType();
    }
}
