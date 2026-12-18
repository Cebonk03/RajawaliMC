// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.util.Vector;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityPushedByEntityAttackEvent extends EntityKnockbackEvent
{
    private final Entity pushedBy;
    
    @ApiStatus.Internal
    public EntityPushedByEntityAttackEvent(final Entity entity, final Cause cause, final Entity pushedBy, final Vector knockback) {
        super(entity, cause, knockback);
        this.pushedBy = pushedBy;
    }
    
    public Entity getPushedBy() {
        return this.pushedBy;
    }
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    public Vector getAcceleration() {
        return this.knockback;
    }
    
    @Deprecated(since = "1.20.6", forRemoval = true)
    public void setAcceleration(final Vector acceleration) {
        super.setKnockback(acceleration);
    }
}
