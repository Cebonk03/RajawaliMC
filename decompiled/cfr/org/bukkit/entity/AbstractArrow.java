/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.List;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface AbstractArrow
extends Projectile {
    @Deprecated(since="1.21", forRemoval=true)
    public int getKnockbackStrength();

    @Deprecated(since="1.21", forRemoval=true)
    public void setKnockbackStrength(int var1);

    public double getDamage();

    public void setDamage(double var1);

    public int getPierceLevel();

    public void setPierceLevel(int var1);

    public boolean isCritical();

    public void setCritical(boolean var1);

    public boolean isInBlock();

    @Deprecated(since="1.21.4")
    @Nullable
    public Block getAttachedBlock();

    @NotNull
    public @Unmodifiable List<Block> getAttachedBlocks();

    @NotNull
    public PickupStatus getPickupStatus();

    public void setPickupStatus(@NotNull PickupStatus var1);

    public boolean isShotFromCrossbow();

    @Deprecated(since="1.21", forRemoval=true)
    public void setShotFromCrossbow(boolean var1);

    @Deprecated(forRemoval=true, since="1.20.4")
    @NotNull
    public ItemStack getItem();

    @Deprecated(forRemoval=true, since="1.20.4")
    public void setItem(@NotNull ItemStack var1);

    @Nullable
    public ItemStack getWeapon();

    public void setWeapon(@NotNull ItemStack var1);

    @Deprecated
    default public PickupRule getPickupRule() {
        return PickupRule.valueOf(this.getPickupStatus().name());
    }

    @Deprecated
    default public void setPickupRule(PickupRule rule) {
        this.setPickupStatus(PickupStatus.valueOf(rule.name()));
    }

    @NotNull
    public ItemStack getItemStack();

    public void setItemStack(@NotNull ItemStack var1);

    public void setLifetimeTicks(int var1);

    public int getLifetimeTicks();

    @NotNull
    public Sound getHitSound();

    public void setHitSound(@NotNull Sound var1);

    public void setShooter(@Nullable ProjectileSource var1, boolean var2);

    public static enum PickupStatus {
        DISALLOWED,
        ALLOWED,
        CREATIVE_ONLY;

    }

    @Deprecated
    public static enum PickupRule {
        DISALLOWED,
        ALLOWED,
        CREATIVE_ONLY;

    }
}

