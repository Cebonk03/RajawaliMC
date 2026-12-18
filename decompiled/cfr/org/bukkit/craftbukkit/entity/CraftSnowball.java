/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftThrowableProjectile;
import org.bukkit.entity.Snowball;

public class CraftSnowball
extends CraftThrowableProjectile
implements Snowball {
    private static transient /* synthetic */ String nWesZyujIi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSnowball(CraftServer server, net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball getHandle() {
        return (net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball)this.entity;
    }
}

