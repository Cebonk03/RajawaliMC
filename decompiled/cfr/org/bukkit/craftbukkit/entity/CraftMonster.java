/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftCreature;
import org.bukkit.craftbukkit.entity.CraftEnemy;

public class CraftMonster
extends CraftCreature
implements org.bukkit.entity.Monster,
CraftEnemy {
    private static transient /* synthetic */ String eiaDKcdwwS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftMonster(CraftServer server, Monster entity) {
        super(server, entity);
    }

    @Override
    public Monster getHandle() {
        return (Monster)this.entity;
    }
}

