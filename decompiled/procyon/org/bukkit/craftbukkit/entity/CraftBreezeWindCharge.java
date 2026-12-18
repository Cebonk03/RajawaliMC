// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.BreezeWindCharge;

public class CraftBreezeWindCharge extends CraftAbstractWindCharge implements BreezeWindCharge
{
    public CraftBreezeWindCharge(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge)super.entity;
    }
}
