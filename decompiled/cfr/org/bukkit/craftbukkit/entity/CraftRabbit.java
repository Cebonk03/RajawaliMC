/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.rabbit.Rabbit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.Rabbit;

public class CraftRabbit
extends CraftAnimals
implements Rabbit {
    private static transient /* synthetic */ String OwURkXOExh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftRabbit(CraftServer server, net.minecraft.world.entity.animal.rabbit.Rabbit entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.rabbit.Rabbit getHandle() {
        return (net.minecraft.world.entity.animal.rabbit.Rabbit)this.entity;
    }

    @Override
    public Rabbit.Type getRabbitType() {
        return Rabbit.Type.values()[this.getHandle().getVariant().ordinal()];
    }

    @Override
    public void setRabbitType(Rabbit.Type type) {
        this.getHandle().setVariant(Rabbit.Variant.values()[type.ordinal()]);
    }

    @Override
    public void setMoreCarrotTicks(int ticks) {
        this.getHandle().moreCarrotTicks = ticks;
    }

    @Override
    public int getMoreCarrotTicks() {
        return this.getHandle().moreCarrotTicks;
    }
}

