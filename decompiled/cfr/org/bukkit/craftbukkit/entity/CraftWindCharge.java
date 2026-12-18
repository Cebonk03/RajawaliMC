/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractWindCharge;
import org.bukkit.entity.WindCharge;

public class CraftWindCharge
extends CraftAbstractWindCharge
implements WindCharge {
    private static transient /* synthetic */ String GwfPRhIHyK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftWindCharge(CraftServer server, net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge getHandle() {
        return (net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge)this.entity;
    }
}

