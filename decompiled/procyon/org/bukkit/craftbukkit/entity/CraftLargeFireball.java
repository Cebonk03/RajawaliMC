// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.LargeFireball;

public class CraftLargeFireball extends CraftSizedFireball implements LargeFireball
{
    public CraftLargeFireball(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball)super.entity;
    }
    
    @Override
    public void setYield(final float yield) {
        super.setYield(yield);
        this.getHandle().explosionPower = (int)yield;
    }
}
