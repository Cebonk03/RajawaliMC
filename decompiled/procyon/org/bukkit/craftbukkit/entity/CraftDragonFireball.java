// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.DragonFireball;

public class CraftDragonFireball extends CraftFireball implements DragonFireball
{
    public CraftDragonFireball(final CraftServer server, final net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball entity) {
        super(server, entity);
    }
}
