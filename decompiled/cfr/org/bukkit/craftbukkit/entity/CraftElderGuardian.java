/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.ElderGuardian;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftGuardian;

public class CraftElderGuardian
extends CraftGuardian
implements org.bukkit.entity.ElderGuardian {
    private static transient /* synthetic */ String WKrlVXrFlk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftElderGuardian(CraftServer server, ElderGuardian entity) {
        super(server, entity);
    }

    @Override
    public boolean isElder() {
        return true;
    }
}

