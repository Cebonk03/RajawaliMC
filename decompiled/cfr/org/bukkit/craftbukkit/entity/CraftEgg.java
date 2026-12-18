/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftThrowableProjectile;
import org.bukkit.entity.Egg;

public class CraftEgg
extends CraftThrowableProjectile
implements Egg {
    private static transient /* synthetic */ String SqkXRLLNMj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEgg(CraftServer server, ThrownEgg entity) {
        super(server, entity);
    }

    @Override
    public ThrownEgg getHandle() {
        return (ThrownEgg)this.entity;
    }
}

