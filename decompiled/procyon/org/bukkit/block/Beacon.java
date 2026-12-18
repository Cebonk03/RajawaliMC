// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import java.util.Collection;
import io.papermc.paper.block.LockableTileState;

public interface Beacon extends LockableTileState
{
    @NotNull
    Collection<LivingEntity> getEntitiesInRange();
    
    int getTier();
    
    @Nullable
    PotionEffect getPrimaryEffect();
    
    void setPrimaryEffect(@Nullable final PotionEffectType p0);
    
    @Nullable
    PotionEffect getSecondaryEffect();
    
    void setSecondaryEffect(@Nullable final PotionEffectType p0);
    
    double getEffectRange();
    
    void setEffectRange(final double p0);
    
    void resetEffectRange();
}
