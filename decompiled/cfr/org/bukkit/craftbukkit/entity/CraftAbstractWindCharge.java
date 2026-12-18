/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftFireball;
import org.bukkit.event.entity.EntityRemoveEvent;

public abstract class CraftAbstractWindCharge
extends CraftFireball
implements org.bukkit.entity.AbstractWindCharge {
    public CraftAbstractWindCharge(CraftServer server, AbstractWindCharge entity) {
        super(server, entity);
    }

    @Override
    public AbstractWindCharge getHandle() {
        return (AbstractWindCharge)this.entity;
    }

    @Override
    public void explode() {
        this.getHandle().explode(this.getHandle().position());
        this.getHandle().discard(EntityRemoveEvent.Cause.EXPLODE);
    }
}

