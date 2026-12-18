// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.bukkit.craftbukkit.entity.CraftEntity;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Entity;

public interface PaperLeashable extends Leashable
{
    net.minecraft.world.entity.Leashable getHandle();
    
    default boolean isLeashed() {
        return this.getHandle().getLeashHolder() != null;
    }
    
    default Entity getLeashHolder() throws IllegalStateException {
        Preconditions.checkState(this.isLeashed(), (Object)"Entity not leashed");
        return this.getHandle().getLeashHolder().getBukkitEntity();
    }
    
    default boolean unleash() {
        if (!this.isLeashed()) {
            return false;
        }
        this.getHandle().removeLeash();
        return true;
    }
    
    default boolean setLeashHolder(final Entity holder) {
        final net.minecraft.world.entity.Leashable handle = this.getHandle();
        if (handle instanceof final net.minecraft.world.entity.Entity entity) {
            if (entity.generation) {
                return false;
            }
        }
        if (holder == null) {
            return this.unleash();
        }
        if (holder.isDead()) {
            return false;
        }
        this.unleash();
        this.getHandle().setLeashedTo(((CraftEntity)holder).getHandle(), true);
        return true;
    }
}
