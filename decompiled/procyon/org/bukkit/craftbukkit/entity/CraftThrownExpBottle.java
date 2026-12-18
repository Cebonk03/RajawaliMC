// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ThrownExpBottle;

public class CraftThrownExpBottle extends CraftThrowableProjectile implements ThrownExpBottle
{
    public CraftThrownExpBottle(final CraftServer server, final ThrownExperienceBottle entity) {
        super(server, entity);
    }
    
    @Override
    public ThrownExperienceBottle getHandle() {
        return (ThrownExperienceBottle)super.entity;
    }
}
