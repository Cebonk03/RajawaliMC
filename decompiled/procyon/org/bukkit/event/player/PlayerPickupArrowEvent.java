// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Item;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.AbstractArrow;

public class PlayerPickupArrowEvent extends PlayerPickupItemEvent
{
    private final AbstractArrow arrow;
    
    @ApiStatus.Internal
    public PlayerPickupArrowEvent(@NotNull final Player player, @NotNull final Item item, @NotNull final AbstractArrow arrow) {
        super(player, item, 0);
        this.arrow = arrow;
    }
    
    @NotNull
    public AbstractArrow getArrow() {
        return this.arrow;
    }
}
