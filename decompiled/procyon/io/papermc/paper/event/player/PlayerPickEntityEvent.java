// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerPickEntityEvent extends PlayerPickItemEvent
{
    private final Entity entity;
    
    @ApiStatus.Internal
    public PlayerPickEntityEvent(final Player player, final Entity entity, final boolean includeData, final int targetSlot, final int sourceSlot) {
        super(player, includeData, targetSlot, sourceSlot);
        this.entity = entity;
    }
    
    public Entity getEntity() {
        return this.entity;
    }
}
