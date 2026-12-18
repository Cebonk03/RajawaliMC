// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.SoundCategory;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.damage.DamageSource;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityDeathEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final DamageSource damageSource;
    private final List<ItemStack> drops;
    private int dropExp;
    private double reviveHealth;
    private boolean shouldPlayDeathSound;
    @Nullable
    private Sound deathSound;
    @Nullable
    private SoundCategory deathSoundCategory;
    private float deathSoundVolume;
    private float deathSoundPitch;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityDeathEvent(@NotNull final LivingEntity livingEntity, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops) {
        this(livingEntity, damageSource, drops, 0);
    }
    
    @ApiStatus.Internal
    public EntityDeathEvent(@NotNull final LivingEntity livingEntity, @NotNull final DamageSource damageSource, @NotNull final List<ItemStack> drops, final int droppedExp) {
        super(livingEntity);
        this.dropExp = 0;
        this.reviveHealth = 0.0;
        this.damageSource = damageSource;
        this.drops = drops;
        this.dropExp = droppedExp;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @NotNull
    public DamageSource getDamageSource() {
        return this.damageSource;
    }
    
    public int getDroppedExp() {
        return this.dropExp;
    }
    
    public void setDroppedExp(final int exp) {
        this.dropExp = exp;
    }
    
    @NotNull
    public List<ItemStack> getDrops() {
        return this.drops;
    }
    
    public double getReviveHealth() {
        return this.reviveHealth;
    }
    
    public void setReviveHealth(final double reviveHealth) throws IllegalArgumentException {
        final double maxHealth = ((LivingEntity)this.entity).getAttribute(Attribute.MAX_HEALTH).getValue();
        if ((maxHealth != 0.0 && reviveHealth <= 0.0) || reviveHealth > maxHealth) {
            throw new IllegalArgumentException("Health must be between 0 (exclusive) and " + maxHealth + " (inclusive), but was " + reviveHealth);
        }
        this.reviveHealth = reviveHealth;
    }
    
    public boolean shouldPlayDeathSound() {
        return this.shouldPlayDeathSound;
    }
    
    public void setShouldPlayDeathSound(final boolean playDeathSound) {
        this.shouldPlayDeathSound = playDeathSound;
    }
    
    @Nullable
    public Sound getDeathSound() {
        return this.deathSound;
    }
    
    public void setDeathSound(@Nullable final Sound sound) {
        this.deathSound = sound;
    }
    
    @Nullable
    public SoundCategory getDeathSoundCategory() {
        return this.deathSoundCategory;
    }
    
    public void setDeathSoundCategory(@Nullable final SoundCategory soundCategory) {
        this.deathSoundCategory = soundCategory;
    }
    
    public float getDeathSoundVolume() {
        return this.deathSoundVolume;
    }
    
    public void setDeathSoundVolume(final float volume) {
        this.deathSoundVolume = volume;
    }
    
    public float getDeathSoundPitch() {
        return this.deathSoundPitch;
    }
    
    public void setDeathSoundPitch(final float pitch) {
        this.deathSoundPitch = pitch;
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
        return EntityDeathEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityDeathEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
