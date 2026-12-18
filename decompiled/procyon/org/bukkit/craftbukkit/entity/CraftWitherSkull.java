// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.WitherSkull;

public class CraftWitherSkull extends CraftFireball implements WitherSkull
{
    public CraftWitherSkull(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull)super.entity;
    }
    
    @Override
    public void setCharged(final boolean charged) {
        this.getHandle().setDangerous(charged);
    }
    
    @Override
    public boolean isCharged() {
        return this.getHandle().isDangerous();
    }
}
