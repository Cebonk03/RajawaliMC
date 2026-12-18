/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.Optionull;
import net.minecraft.core.Vec3i;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAgeable;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Dolphin;

public class CraftDolphin
extends CraftAgeable
implements Dolphin {
    private static transient /* synthetic */ String fxkLSeXQQd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDolphin(CraftServer server, net.minecraft.world.entity.animal.dolphin.Dolphin entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.dolphin.Dolphin getHandle() {
        return (net.minecraft.world.entity.animal.dolphin.Dolphin)this.entity;
    }

    @Override
    public int getMoistness() {
        return this.getHandle().getMoistnessLevel();
    }

    @Override
    public void setMoistness(int moistness) {
        this.getHandle().setMoisntessLevel(moistness);
    }

    @Override
    public void setHasFish(boolean hasFish) {
        this.getHandle().setGotFish(hasFish);
    }

    @Override
    public boolean hasFish() {
        return this.getHandle().gotFish();
    }

    @Override
    public Location getTreasureLocation() {
        return Optionull.map(this.getHandle().treasurePos, pos -> CraftLocation.toBukkit((Vec3i)pos, this.getHandle().level()));
    }

    @Override
    public void setTreasureLocation(Location location) {
        this.getHandle().treasurePos = location == null ? null : CraftLocation.toBlockPosition(location);
    }
}

