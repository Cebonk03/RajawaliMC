// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.WindCharge;

public class CraftWindCharge extends CraftAbstractWindCharge implements WindCharge
{
    public CraftWindCharge(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge)super.entity;
    }
}
