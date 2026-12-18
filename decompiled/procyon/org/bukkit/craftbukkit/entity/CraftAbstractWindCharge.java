// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.AbstractWindCharge;

public abstract class CraftAbstractWindCharge extends CraftFireball implements AbstractWindCharge
{
    public CraftAbstractWindCharge(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)super.entity;
    }
    
    @Override
    public void explode() {
        this.getHandle().explode(this.getHandle().position());
        this.getHandle().discard(EntityRemoveEvent.Cause.EXPLODE);
    }
}
