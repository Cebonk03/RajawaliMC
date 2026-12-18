/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.squid.Squid;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAgeable;

public class CraftSquid
extends CraftAgeable
implements org.bukkit.entity.Squid {
    private static transient /* synthetic */ String WbyEfOGCcM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSquid(CraftServer server, Squid entity) {
        super(server, entity);
    }

    @Override
    public Squid getHandle() {
        return (Squid)this.entity;
    }
}

