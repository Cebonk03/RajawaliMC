/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.nautilus.Nautilus;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractNautilus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftNautilus
extends CraftAbstractNautilus
implements org.bukkit.entity.Nautilus {
    private static transient /* synthetic */ String fPPPGAjuWl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftNautilus(CraftServer server, Nautilus entity) {
        super(server, entity);
    }

    @Override
    public Nautilus getHandle() {
        return (Nautilus)this.entity;
    }
}

