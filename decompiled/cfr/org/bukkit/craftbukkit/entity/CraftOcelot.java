/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.feline.Ocelot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.Ocelot;

public class CraftOcelot
extends CraftAnimals
implements org.bukkit.entity.Ocelot {
    private static transient /* synthetic */ String UXgrxzKRBZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftOcelot(CraftServer server, Ocelot ocelot) {
        super(server, ocelot);
    }

    @Override
    public Ocelot getHandle() {
        return (Ocelot)this.entity;
    }

    @Override
    public boolean isTrusting() {
        return this.getHandle().isTrusting();
    }

    @Override
    public void setTrusting(boolean trust) {
        this.getHandle().setTrusting(trust);
    }

    @Override
    public Ocelot.Type getCatType() {
        return Ocelot.Type.WILD_OCELOT;
    }

    @Override
    public void setCatType(Ocelot.Type type) {
        throw new UnsupportedOperationException("Cats are now a different entity!");
    }
}

