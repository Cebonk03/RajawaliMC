/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;

public class CraftBlockAttachedEntity
extends CraftEntity {
    private static transient /* synthetic */ String IzDVHUSAAC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBlockAttachedEntity(CraftServer server, BlockAttachedEntity entity) {
        super(server, entity);
    }

    @Override
    public BlockAttachedEntity getHandle() {
        return (BlockAttachedEntity)this.entity;
    }
}

