/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftFish;
import org.bukkit.entity.Tadpole;

public class CraftTadpole
extends CraftFish
implements Tadpole {
    private static transient /* synthetic */ String IWxyQKeyNK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTadpole(CraftServer server, net.minecraft.world.entity.animal.frog.Tadpole entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.frog.Tadpole getHandle() {
        return (net.minecraft.world.entity.animal.frog.Tadpole)this.entity;
    }

    @Override
    public int getAge() {
        return this.getHandle().age;
    }

    @Override
    public void setAge(int age) {
        this.getHandle().age = age;
    }

    @Override
    public void setAgeLock(boolean lock) {
        this.getHandle().ageLocked = lock;
    }

    @Override
    public boolean getAgeLock() {
        return this.getHandle().ageLocked;
    }
}

