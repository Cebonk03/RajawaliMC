/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.LlamaSpit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.AbstractProjectile;

public class CraftLlamaSpit
extends AbstractProjectile
implements org.bukkit.entity.LlamaSpit {
    private static transient /* synthetic */ String LIMFFeVQbd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLlamaSpit(CraftServer server, LlamaSpit entity) {
        super(server, entity);
    }

    @Override
    public LlamaSpit getHandle() {
        return (LlamaSpit)this.entity;
    }
}

