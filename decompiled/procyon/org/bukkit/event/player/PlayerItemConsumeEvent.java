// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.bukkit.Material;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerItemConsumeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final EquipmentSlot hand;
    private ItemStack item;
    @Nullable
    private ItemStack replacement;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerItemConsumeEvent(@NotNull final Player player, @NotNull final ItemStack item, @NotNull final EquipmentSlot hand) {
        super(player);
        this.item = item;
        this.hand = hand;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerItemConsumeEvent(@NotNull final Player player, @NotNull final ItemStack item) {
        this(player, item, EquipmentSlot.HAND);
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.item.clone();
    }
    
    public void setItem(@Nullable final ItemStack item) {
        if (item == null) {
            this.item = new ItemStack(Material.AIR);
        }
        else {
            this.item = item;
        }
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @Nullable
    public ItemStack getReplacement() {
        return this.replacement;
    }
    
    public void setReplacement(@Nullable final ItemStack replacement) {
        this.replacement = replacement;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerItemConsumeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerItemConsumeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
