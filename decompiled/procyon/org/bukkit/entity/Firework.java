// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.ItemStack;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.meta.FireworkMeta;

public interface Firework extends Projectile
{
    @NotNull
    FireworkMeta getFireworkMeta();
    
    void setFireworkMeta(@NotNull final FireworkMeta p0);
    
    boolean setAttachedTo(@Nullable final LivingEntity p0);
    
    @Nullable
    LivingEntity getAttachedTo();
    
    @Deprecated(forRemoval = true)
    boolean setLife(final int p0);
    
    @Deprecated(forRemoval = true)
    int getLife();
    
    @Deprecated(forRemoval = true)
    boolean setMaxLife(final int p0);
    
    @Deprecated(forRemoval = true)
    int getMaxLife();
    
    void detonate();
    
    boolean isDetonated();
    
    boolean isShotAtAngle();
    
    void setShotAtAngle(final boolean p0);
    
    @Nullable
    UUID getSpawningEntity();
    
    @Deprecated
    @Nullable
    default LivingEntity getBoostedEntity() {
        return this.getAttachedTo();
    }
    
    @NotNull
    ItemStack getItem();
    
    void setItem(@Nullable final ItemStack p0);
    
    int getTicksFlown();
    
    void setTicksFlown(final int p0);
    
    int getTicksToDetonate();
    
    void setTicksToDetonate(final int p0);
}
