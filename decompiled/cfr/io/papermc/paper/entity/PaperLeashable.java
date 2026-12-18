/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.Leashable;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;

public interface PaperLeashable
extends Leashable {
    public net.minecraft.world.entity.Leashable getHandle();

    @Override
    default public boolean isLeashed() {
        return this.getHandle().getLeashHolder() != null;
    }

    @Override
    default public Entity getLeashHolder() throws IllegalStateException {
        Preconditions.checkState(this.isLeashed(), "Entity not leashed");
        return this.getHandle().getLeashHolder().getBukkitEntity();
    }

    private boolean unleash() {
        if (!this.isLeashed()) {
            return false;
        }
        this.getHandle().removeLeash();
        return true;
    }

    @Override
    default public boolean setLeashHolder(Entity holder) {
        net.minecraft.world.entity.Leashable leashable = this.getHandle();
        if (leashable instanceof net.minecraft.world.entity.Entity) {
            net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity)((Object)leashable);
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

