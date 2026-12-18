// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import org.bukkit.event.entity.EntityRemoveEvent;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.TriState;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Item;

public class CraftItem extends CraftEntity implements Item
{
    private static final int NO_AGE_TIME = -32768;
    private static final int NO_PICKUP_TIME = 32767;
    
    public CraftItem(final CraftServer server, final ItemEntity entity) {
        super(server, entity);
    }
    
    @Override
    public ItemEntity getHandle() {
        return (ItemEntity)super.entity;
    }
    
    @Override
    public ItemStack getItemStack() {
        return CraftItemStack.asCraftMirror(this.getHandle().getItem());
    }
    
    @Override
    public void setItemStack(final ItemStack stack) {
        this.getHandle().setItem(CraftItemStack.asNMSCopy(stack));
    }
    
    @Override
    public int getPickupDelay() {
        return this.getHandle().pickupDelay;
    }
    
    @Override
    public void setPickupDelay(final int delay) {
        this.getHandle().pickupDelay = Math.min(delay, 32767);
    }
    
    @Override
    public void setUnlimitedLifetime(final boolean unlimited) {
        if (unlimited) {
            this.getHandle().age = -32768;
        }
        else {
            this.getHandle().age = this.getTicksLived();
        }
    }
    
    @Override
    public boolean isUnlimitedLifetime() {
        return this.getHandle().age == -32768;
    }
    
    @Override
    public void setTicksLived(final int value) {
        super.setTicksLived(value);
        if (!this.isUnlimitedLifetime()) {
            this.getHandle().age = value;
        }
    }
    
    @Override
    public boolean canMobPickup() {
        return this.getHandle().canMobPickup;
    }
    
    @Override
    public void setCanMobPickup(final boolean canMobPickup) {
        this.getHandle().canMobPickup = canMobPickup;
    }
    
    @Override
    public boolean canPlayerPickup() {
        return this.getHandle().pickupDelay != 32767;
    }
    
    @Override
    public void setCanPlayerPickup(final boolean canPlayerPickup) {
        this.getHandle().pickupDelay = (canPlayerPickup ? 0 : 32767);
    }
    
    @Override
    public boolean willAge() {
        return this.getHandle().age != -32768;
    }
    
    @Override
    public void setWillAge(final boolean willAge) {
        this.getHandle().age = (willAge ? 0 : -32768);
    }
    
    @NotNull
    @Override
    public TriState getFrictionState() {
        return this.getHandle().frictionState;
    }
    
    @Override
    public void setFrictionState(@NotNull final TriState state) {
        Preconditions.checkArgument(state != null, (Object)"state may not be null");
        this.getHandle().frictionState = state;
    }
    
    @Override
    public int getHealth() {
        return this.getHandle().health;
    }
    
    @Override
    public void setHealth(final int health) {
        if (health <= 0) {
            this.getHandle().getItem().onDestroyed(this.getHandle());
            this.getHandle().discard(EntityRemoveEvent.Cause.PLUGIN);
        }
        else {
            this.getHandle().health = health;
        }
    }
    
    @Override
    public void setOwner(final UUID uuid) {
        this.getHandle().setTarget(uuid);
    }
    
    @Override
    public UUID getOwner() {
        return this.getHandle().target;
    }
    
    @Override
    public void setThrower(final UUID uuid) {
        this.getHandle().thrower = ((uuid == null) ? null : EntityReference.of(uuid));
    }
    
    @Override
    public UUID getThrower() {
        return Optionull.map(this.getHandle().thrower, EntityReference::getUUID);
    }
}
