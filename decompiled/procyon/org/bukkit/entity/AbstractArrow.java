// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Block;

public interface AbstractArrow extends Projectile
{
    @Deprecated(since = "1.21", forRemoval = true)
    int getKnockbackStrength();
    
    @Deprecated(since = "1.21", forRemoval = true)
    void setKnockbackStrength(final int p0);
    
    double getDamage();
    
    void setDamage(final double p0);
    
    int getPierceLevel();
    
    void setPierceLevel(final int p0);
    
    boolean isCritical();
    
    void setCritical(final boolean p0);
    
    boolean isInBlock();
    
    @Deprecated(since = "1.21.4")
    @Nullable
    Block getAttachedBlock();
    
    @NotNull
    List<Block> getAttachedBlocks();
    
    @NotNull
    PickupStatus getPickupStatus();
    
    void setPickupStatus(@NotNull final PickupStatus p0);
    
    boolean isShotFromCrossbow();
    
    @Deprecated(since = "1.21", forRemoval = true)
    void setShotFromCrossbow(final boolean p0);
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    @NotNull
    ItemStack getItem();
    
    @Deprecated(forRemoval = true, since = "1.20.4")
    void setItem(@NotNull final ItemStack p0);
    
    @Nullable
    ItemStack getWeapon();
    
    void setWeapon(@NotNull final ItemStack p0);
    
    @Deprecated
    default PickupRule getPickupRule() {
        return PickupRule.valueOf(this.getPickupStatus().name());
    }
    
    @Deprecated
    default void setPickupRule(final PickupRule rule) {
        this.setPickupStatus(PickupStatus.valueOf(rule.name()));
    }
    
    @NotNull
    ItemStack getItemStack();
    
    void setItemStack(@NotNull final ItemStack p0);
    
    void setLifetimeTicks(final int p0);
    
    int getLifetimeTicks();
    
    @NotNull
    Sound getHitSound();
    
    void setHitSound(@NotNull final Sound p0);
    
    void setShooter(@Nullable final ProjectileSource p0, final boolean p1);
    
    public enum PickupStatus
    {
        DISALLOWED, 
        ALLOWED, 
        CREATIVE_ONLY;
    }
    
    @Deprecated
    public enum PickupRule
    {
        DISALLOWED, 
        ALLOWED, 
        CREATIVE_ONLY;
    }
}
