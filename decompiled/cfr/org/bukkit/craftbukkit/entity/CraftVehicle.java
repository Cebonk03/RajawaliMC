/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Vehicle;

public abstract class CraftVehicle
extends CraftEntity
implements Vehicle {
    public CraftVehicle(CraftServer server, Entity entity) {
        super(server, entity);
    }
}

