/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import java.util.List;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.attribute.Attribute;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityDeathEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final DamageSource damageSource;
    private final List<ItemStack> drops;
    private int dropExp = 0;
    private double reviveHealth = 0.0;
    private boolean shouldPlayDeathSound;
    @Nullable
    private Sound deathSound;
    @Nullable
    private SoundCategory deathSoundCategory;
    private float deathSoundVolume;
    private float deathSoundPitch;
    private boolean cancelled;
    private static transient /* synthetic */ String QQPnjTmPWn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityDeathEvent(@NotNull LivingEntity livingEntity, @NotNull DamageSource damageSource, @NotNull List<ItemStack> drops) {
        this(livingEntity, damageSource, drops, 0);
    }

    @ApiStatus.Internal
    public EntityDeathEvent(@NotNull LivingEntity livingEntity, @NotNull DamageSource damageSource, @NotNull List<ItemStack> drops, int droppedExp) {
        super(livingEntity);
        this.damageSource = damageSource;
        this.drops = drops;
        this.dropExp = droppedExp;
    }

    @Override
    @NotNull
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

    public void setDroppedExp(int exp) {
        this.dropExp = exp;
    }

    @NotNull
    public List<ItemStack> getDrops() {
        return this.drops;
    }

    public double getReviveHealth() {
        return this.reviveHealth;
    }

    public void setReviveHealth(double reviveHealth) throws IllegalArgumentException {
        double maxHealth = ((LivingEntity)this.entity).getAttribute(Attribute.MAX_HEALTH).getValue();
        if (maxHealth != 0.0 && reviveHealth <= 0.0 || reviveHealth > maxHealth) {
            throw new IllegalArgumentException("Health must be between 0 (exclusive) and " + maxHealth + " (inclusive), but was " + reviveHealth);
        }
        this.reviveHealth = reviveHealth;
    }

    public boolean shouldPlayDeathSound() {
        return this.shouldPlayDeathSound;
    }

    public void setShouldPlayDeathSound(boolean playDeathSound) {
        this.shouldPlayDeathSound = playDeathSound;
    }

    @Nullable
    public Sound getDeathSound() {
        return this.deathSound;
    }

    public void setDeathSound(@Nullable Sound sound) {
        this.deathSound = sound;
    }

    @Nullable
    public SoundCategory getDeathSoundCategory() {
        return this.deathSoundCategory;
    }

    public void setDeathSoundCategory(@Nullable SoundCategory soundCategory) {
        this.deathSoundCategory = soundCategory;
    }

    public float getDeathSoundVolume() {
        return this.deathSoundVolume;
    }

    public void setDeathSoundVolume(float volume) {
        this.deathSoundVolume = volume;
    }

    public float getDeathSoundPitch() {
        return this.deathSoundPitch;
    }

    public void setDeathSoundPitch(float pitch) {
        this.deathSoundPitch = pitch;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

