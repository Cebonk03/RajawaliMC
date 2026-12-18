// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityUnleashEvent;

public class PlayerUnleashEntityEvent extends EntityUnleashEvent implements Cancellable
{
    private final Player player;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerUnleashEntityEvent(@NotNull final Entity entity, @NotNull final Player player, @NotNull final EquipmentSlot hand, final boolean dropLeash) {
        super(entity, UnleashReason.PLAYER_UNLEASH, dropLeash);
        this.player = player;
        this.hand = hand;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerUnleashEntityEvent(@NotNull final Entity entity, @NotNull final Player player, @NotNull final EquipmentSlot hand) {
        this(entity, player, hand, false);
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerUnleashEntityEvent(@NotNull final Entity entity, @NotNull final Player player) {
        this(entity, player, EquipmentSlot.HAND);
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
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
