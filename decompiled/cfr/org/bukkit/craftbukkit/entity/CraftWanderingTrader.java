/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractVillager;
import org.bukkit.craftbukkit.util.CraftLocation;

public class CraftWanderingTrader
extends CraftAbstractVillager
implements org.bukkit.entity.WanderingTrader {
    private static transient /* synthetic */ String DZFziYiSUB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftWanderingTrader(CraftServer server, WanderingTrader entity) {
        super(server, entity);
    }

    @Override
    public WanderingTrader getHandle() {
        return (WanderingTrader)this.entity;
    }

    @Override
    public int getDespawnDelay() {
        return this.getHandle().getDespawnDelay();
    }

    @Override
    public void setDespawnDelay(int despawnDelay) {
        this.getHandle().setDespawnDelay(despawnDelay);
    }

    @Override
    public void setCanDrinkPotion(boolean bool) {
        this.getHandle().canDrinkPotion = bool;
    }

    @Override
    public boolean canDrinkPotion() {
        return this.getHandle().canDrinkPotion;
    }

    @Override
    public void setCanDrinkMilk(boolean bool) {
        this.getHandle().canDrinkMilk = bool;
    }

    @Override
    public boolean canDrinkMilk() {
        return this.getHandle().canDrinkMilk;
    }

    @Override
    public Location getWanderingTowards() {
        BlockPos pos = this.getHandle().getWanderTarget();
        if (pos == null) {
            return null;
        }
        return CraftLocation.toBukkit((Vec3i)pos, this.getHandle().level());
    }

    @Override
    public void setWanderingTowards(Location location) {
        BlockPos pos = null;
        if (location != null) {
            pos = CraftLocation.toBlockPosition(location);
        }
        this.getHandle().setWanderTarget(pos);
    }
}

