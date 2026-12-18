/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Vec3i;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Turtle;

public class CraftTurtle
extends CraftAnimals
implements Turtle {
    private static transient /* synthetic */ String nSBPAoHIyu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTurtle(CraftServer server, net.minecraft.world.entity.animal.turtle.Turtle entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.turtle.Turtle getHandle() {
        return (net.minecraft.world.entity.animal.turtle.Turtle)this.entity;
    }

    @Override
    public boolean hasEgg() {
        return this.getHandle().hasEgg();
    }

    @Override
    public boolean isLayingEgg() {
        return this.getHandle().isLayingEgg();
    }

    @Override
    public Location getHome() {
        return CraftLocation.toBukkit((Vec3i)this.getHandle().homePos, this.getHandle().level());
    }

    @Override
    public void setHome(Location location) {
        this.getHandle().homePos = CraftLocation.toBlockPosition(location);
    }

    @Override
    public boolean isGoingHome() {
        return this.getHandle().goingHome;
    }

    @Override
    public void setHasEgg(boolean hasEgg) {
        this.getHandle().setHasEgg(hasEgg);
    }
}

