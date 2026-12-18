// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderPearl;

public class CraftEnderPearl extends CraftThrowableProjectile implements EnderPearl
{
    public CraftEnderPearl(final CraftServer server, final ThrownEnderpearl entity) {
        super(server, entity);
    }
    
    @Override
    public ThrownEnderpearl getHandle() {
        return (ThrownEnderpearl)super.entity;
    }
}
