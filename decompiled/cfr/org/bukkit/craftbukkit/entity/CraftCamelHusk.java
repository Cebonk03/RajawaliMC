/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftCamel;
import org.bukkit.entity.CamelHusk;

public class CraftCamelHusk
extends CraftCamel
implements CamelHusk {
    private static transient /* synthetic */ String sgpkWQdIuj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCamelHusk(CraftServer server, net.minecraft.world.entity.animal.camel.CamelHusk entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.camel.CamelHusk getHandle() {
        return (net.minecraft.world.entity.animal.camel.CamelHusk)this.entity;
    }
}

