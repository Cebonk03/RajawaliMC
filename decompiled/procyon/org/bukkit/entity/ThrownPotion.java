// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.potion.PotionEffect;
import java.util.Collection;

public interface ThrownPotion extends ThrowableProjectile
{
    @NotNull
    Collection<PotionEffect> getEffects();
    
    @NotNull
    ItemStack getItem();
    
    void setItem(@NotNull final ItemStack p0);
    
    @NotNull
    PotionMeta getPotionMeta();
    
    void setPotionMeta(@NotNull final PotionMeta p0);
    
    void splash();
}
