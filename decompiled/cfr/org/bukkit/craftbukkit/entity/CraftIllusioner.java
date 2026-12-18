/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftSpellcaster;
import org.bukkit.entity.Illusioner;

public class CraftIllusioner
extends CraftSpellcaster
implements Illusioner,
CraftRangedEntity<net.minecraft.world.entity.monster.illager.Illusioner> {
    private static transient /* synthetic */ String wOFjmPoKiA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftIllusioner(CraftServer server, net.minecraft.world.entity.monster.illager.Illusioner entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.monster.illager.Illusioner getHandle() {
        return (net.minecraft.world.entity.monster.illager.Illusioner)this.entity;
    }
}

