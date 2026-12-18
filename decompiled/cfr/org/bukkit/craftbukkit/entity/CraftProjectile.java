/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.Projectile;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.AbstractProjectile;

public abstract class CraftProjectile
extends AbstractProjectile
implements org.bukkit.entity.Projectile {
    public CraftProjectile(CraftServer server, Projectile entity) {
        super(server, entity);
    }

    @Override
    public Projectile getHandle() {
        return (Projectile)this.entity;
    }
}

