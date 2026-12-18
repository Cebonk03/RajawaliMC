/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractWindCharge;
import org.bukkit.entity.BreezeWindCharge;

public class CraftBreezeWindCharge
extends CraftAbstractWindCharge
implements BreezeWindCharge {
    private static transient /* synthetic */ String PAalBXgUKE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBreezeWindCharge(CraftServer server, net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge)this.entity;
    }
}

