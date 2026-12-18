// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockState;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;

public class EntityBlockFormEvent extends BlockFormEvent
{
    private final Entity entity;
    
    @ApiStatus.Internal
    public EntityBlockFormEvent(@NotNull final Entity entity, @NotNull final Block block, @NotNull final BlockState blockstate) {
        super(block, blockstate);
        this.entity = entity;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
}
