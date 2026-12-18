// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.bukkit.craftbukkit.CraftServer;

public class CraftBlockAttachedEntity extends CraftEntity
{
    public CraftBlockAttachedEntity(final CraftServer server, final BlockAttachedEntity entity) {
        super(server, entity);
    }
    
    @Override
    public BlockAttachedEntity getHandle() {
        return (BlockAttachedEntity)super.entity;
    }
}
