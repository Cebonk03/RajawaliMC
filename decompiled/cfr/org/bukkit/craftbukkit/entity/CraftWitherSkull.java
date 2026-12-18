/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftFireball;

public class CraftWitherSkull
extends CraftFireball
implements org.bukkit.entity.WitherSkull {
    private static transient /* synthetic */ String yWcUkGuFMF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftWitherSkull(CraftServer server, WitherSkull entity) {
        super(server, entity);
    }

    @Override
    public WitherSkull getHandle() {
        return (WitherSkull)this.entity;
    }

    @Override
    public void setCharged(boolean charged) {
        this.getHandle().setDangerous(charged);
    }

    @Override
    public boolean isCharged() {
        return this.getHandle().isDangerous();
    }
}

