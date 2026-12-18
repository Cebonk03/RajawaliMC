// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import io.papermc.paper.event.block.CompostItemEvent;

@NullMarked
public class EntityCompostItemEvent extends CompostItemEvent implements Cancellable
{
    private final Entity entity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityCompostItemEvent(final Entity entity, final Block composter, final ItemStack item, final boolean willRaiseLevel) {
        super(composter, item, willRaiseLevel);
        this.entity = entity;
    }
    
    public Entity getEntity() {
        return this.entity;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}
