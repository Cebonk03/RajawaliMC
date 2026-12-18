/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftZombie;

public class CraftDrowned
extends CraftZombie
implements org.bukkit.entity.Drowned,
CraftRangedEntity<Drowned> {
    private static transient /* synthetic */ String kQIUoDdlRf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDrowned(CraftServer server, Drowned entity) {
        super(server, entity);
    }

    @Override
    public Drowned getHandle() {
        return (Drowned)this.entity;
    }
}

