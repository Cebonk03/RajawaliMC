/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.EvokerFangs;

public class CraftEvokerFangs
extends CraftEntity
implements EvokerFangs {
    private static transient /* synthetic */ String tCbfyvECzr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEvokerFangs(CraftServer server, net.minecraft.world.entity.projectile.EvokerFangs entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.projectile.EvokerFangs getHandle() {
        return (net.minecraft.world.entity.projectile.EvokerFangs)this.entity;
    }

    @Override
    public org.bukkit.entity.LivingEntity getOwner() {
        LivingEntity owner = this.getHandle().getOwner();
        return owner == null ? null : (org.bukkit.entity.LivingEntity)((Object)owner.getBukkitEntity());
    }

    @Override
    public void setOwner(org.bukkit.entity.LivingEntity owner) {
        this.getHandle().setOwner(owner == null ? null : ((CraftLivingEntity)owner).getHandle());
    }

    @Override
    public int getAttackDelay() {
        return this.getHandle().warmupDelayTicks;
    }

    @Override
    public void setAttackDelay(int delay) {
        Preconditions.checkArgument(delay >= 0, "Delay must be positive");
        this.getHandle().warmupDelayTicks = delay;
    }
}

