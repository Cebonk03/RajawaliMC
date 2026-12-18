/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftSizedFireball;

public class CraftSmallFireball
extends CraftSizedFireball
implements org.bukkit.entity.SmallFireball {
    private static transient /* synthetic */ String TeoMdeEUAB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSmallFireball(CraftServer server, SmallFireball entity) {
        super(server, entity);
    }

    @Override
    public SmallFireball getHandle() {
        return (SmallFireball)this.entity;
    }
}

