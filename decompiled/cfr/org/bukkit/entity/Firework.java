/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Firework
extends Projectile {
    @NotNull
    public FireworkMeta getFireworkMeta();

    public void setFireworkMeta(@NotNull FireworkMeta var1);

    public boolean setAttachedTo(@Nullable LivingEntity var1);

    @Nullable
    public LivingEntity getAttachedTo();

    @Deprecated(forRemoval=true)
    public boolean setLife(int var1);

    @Deprecated(forRemoval=true)
    public int getLife();

    @Deprecated(forRemoval=true)
    public boolean setMaxLife(int var1);

    @Deprecated(forRemoval=true)
    public int getMaxLife();

    public void detonate();

    public boolean isDetonated();

    public boolean isShotAtAngle();

    public void setShotAtAngle(boolean var1);

    @Nullable
    public UUID getSpawningEntity();

    @Deprecated
    @Nullable
    default public LivingEntity getBoostedEntity() {
        return this.getAttachedTo();
    }

    @NotNull
    public ItemStack getItem();

    public void setItem(@Nullable ItemStack var1);

    public int getTicksFlown();

    public void setTicksFlown(int var1);

    public int getTicksToDetonate();

    public void setTicksToDetonate(int var1);
}

