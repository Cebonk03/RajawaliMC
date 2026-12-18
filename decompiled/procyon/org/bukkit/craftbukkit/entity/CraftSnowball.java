// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Snowball;

public class CraftSnowball extends CraftThrowableProjectile implements Snowball
{
    public CraftSnowball(final CraftServer server, final net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball getHandle() {
        return (net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball)super.entity;
    }
}
