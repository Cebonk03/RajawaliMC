/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperShearable;
import org.bukkit.DyeColor;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.bukkit.entity.Sheep;

public class CraftSheep
extends CraftAnimals
implements Sheep,
PaperShearable {
    private static transient /* synthetic */ String ZqjnAJWAjj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSheep(CraftServer server, net.minecraft.world.entity.animal.sheep.Sheep entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.sheep.Sheep getHandle() {
        return (net.minecraft.world.entity.animal.sheep.Sheep)this.entity;
    }

    @Override
    public DyeColor getColor() {
        return DyeColor.getByWoolData((byte)this.getHandle().getColor().getId());
    }

    @Override
    public void setColor(DyeColor color) {
        this.getHandle().setColor(net.minecraft.world.item.DyeColor.byId(color.getWoolData()));
    }

    @Override
    public boolean isSheared() {
        return this.getHandle().isSheared();
    }

    @Override
    public void setSheared(boolean flag) {
        this.getHandle().setSheared(flag);
    }
}

