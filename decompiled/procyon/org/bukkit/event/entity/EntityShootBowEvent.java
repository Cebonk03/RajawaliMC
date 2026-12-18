// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityShootBowEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack bow;
    private final ItemStack consumable;
    private Entity projectile;
    private final EquipmentSlot hand;
    private final float force;
    private boolean consumeItem;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public EntityShootBowEvent(@NotNull final LivingEntity shooter, @Nullable final ItemStack bow, @NotNull final Entity projectile, final float force) {
        this(shooter, bow, new ItemStack(Material.AIR), projectile, force);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public EntityShootBowEvent(@NotNull final LivingEntity shooter, @Nullable final ItemStack bow, @NotNull final ItemStack arrowItem, @NotNull final Entity projectile, final float force) {
        this(shooter, bow, arrowItem, projectile, EquipmentSlot.HAND, force, true);
    }
    
    @ApiStatus.Internal
    public EntityShootBowEvent(@NotNull final LivingEntity shooter, @Nullable final ItemStack bow, @Nullable final ItemStack consumable, @NotNull final Entity projectile, @NotNull final EquipmentSlot hand, final float force, final boolean consumeItem) {
        super(shooter);
        this.bow = bow;
        this.consumable = consumable;
        this.projectile = projectile;
        this.hand = hand;
        this.force = force;
        this.consumeItem = consumeItem;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @Nullable
    public ItemStack getBow() {
        return this.bow;
    }
    
    @Nullable
    public ItemStack getConsumable() {
        return this.consumable;
    }
    
    @NotNull
    public Entity getProjectile() {
        return this.projectile;
    }
    
    public void setProjectile(@NotNull final Entity projectile) {
        this.projectile = projectile;
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    public float getForce() {
        return this.force;
    }
    
    @Deprecated(since = "1.20.5")
    public void setConsumeItem(final boolean consumeItem) {
        this.consumeItem = consumeItem;
    }
    
    public boolean shouldConsumeItem() {
        return this.consumeItem;
    }
    
    @Deprecated
    @Nullable
    public ItemStack getArrowItem() {
        return this.getConsumable();
    }
    
    @Deprecated
    public void setConsumeArrow(final boolean consumeArrow) {
        this.setConsumeItem(consumeArrow);
    }
    
    @Deprecated
    public boolean getConsumeArrow() {
        return this.shouldConsumeItem();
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
        return EntityShootBowEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityShootBowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
