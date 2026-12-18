// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Damageable extends ItemMeta
{
    boolean hasDamage();
    
    int getDamage();
    
    void setDamage(final int p0);
    
    boolean hasDamageValue();
    
    void resetDamage();
    
    boolean hasMaxDamage();
    
    int getMaxDamage();
    
    void setMaxDamage(@Nullable final Integer p0);
    
    @NotNull
    Damageable clone();
}
