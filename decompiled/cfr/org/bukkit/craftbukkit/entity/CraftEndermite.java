/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.Endermite;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftMonster;

public class CraftEndermite
extends CraftMonster
implements org.bukkit.entity.Endermite {
    private static transient /* synthetic */ String bcvOANwbzg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEndermite(CraftServer server, Endermite entity) {
        super(server, entity);
    }

    @Override
    public Endermite getHandle() {
        return (Endermite)this.entity;
    }

    @Override
    public boolean isPlayerSpawned() {
        return false;
    }

    @Override
    public void setPlayerSpawned(boolean playerSpawned) {
    }

    @Override
    public void setLifetimeTicks(int ticks) {
        this.getHandle().life = ticks;
    }

    @Override
    public int getLifetimeTicks() {
        return this.getHandle().life;
    }
}

