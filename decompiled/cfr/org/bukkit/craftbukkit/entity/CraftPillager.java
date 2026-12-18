/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import net.minecraft.world.entity.monster.illager.Pillager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftIllager;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;

public class CraftPillager
extends CraftIllager
implements org.bukkit.entity.Pillager,
CraftRangedEntity<Pillager> {
    private static transient /* synthetic */ String MZOjoyazfv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftPillager(CraftServer server, Pillager entity) {
        super(server, entity);
    }

    @Override
    public Pillager getHandle() {
        return (Pillager)this.entity;
    }

    @Override
    public Inventory getInventory() {
        return new CraftInventory(this.getHandle().inventory);
    }
}

