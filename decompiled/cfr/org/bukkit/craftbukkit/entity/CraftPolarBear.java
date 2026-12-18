/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.PolarBear;

public class CraftPolarBear
extends CraftAnimals
implements PolarBear {
    private static transient /* synthetic */ String LzelZzMezx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftPolarBear(CraftServer server, net.minecraft.world.entity.animal.polarbear.PolarBear entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.polarbear.PolarBear getHandle() {
        return (net.minecraft.world.entity.animal.polarbear.PolarBear)this.entity;
    }

    @Override
    public boolean isStanding() {
        return this.getHandle().isStanding();
    }

    @Override
    public void setStanding(boolean standing) {
        this.getHandle().setStanding(standing);
    }
}

