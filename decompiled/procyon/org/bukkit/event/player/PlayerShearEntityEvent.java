// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import java.util.Collection;
import java.util.Collections;
import org.bukkit.Material;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.List;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerShearEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity entity;
    private final ItemStack item;
    private final EquipmentSlot hand;
    private List<ItemStack> drops;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerShearEntityEvent(@NotNull final Player player, @NotNull final Entity entity, @NotNull final ItemStack item, @NotNull final EquipmentSlot hand, @NotNull final List<ItemStack> drops) {
        super(player);
        this.entity = entity;
        this.item = item;
        this.hand = hand;
        this.drops = drops;
    }
    
    @Deprecated(since = "1.15.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerShearEntityEvent(@NotNull final Player player, @NotNull final Entity entity) {
        this(player, entity, new ItemStack(Material.SHEARS), EquipmentSlot.HAND, Collections.emptyList());
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.item.clone();
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @NotNull
    public List<ItemStack> getDrops() {
        return this.drops;
    }
    
    public void setDrops(@NotNull final List<ItemStack> drops) {
        this.drops = List.copyOf((Collection<? extends ItemStack>)drops);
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
        return PlayerShearEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerShearEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
