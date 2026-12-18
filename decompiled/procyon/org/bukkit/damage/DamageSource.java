// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.damage;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface DamageSource
{
    @NotNull
    DamageType getDamageType();
    
    @Nullable
    Entity getCausingEntity();
    
    @Nullable
    Entity getDirectEntity();
    
    @Nullable
    Location getDamageLocation();
    
    @Nullable
    Location getSourceLocation();
    
    boolean isIndirect();
    
    float getFoodExhaustion();
    
    boolean scalesWithDifficulty();
    
    @NotNull
    default Builder builder(@NotNull final DamageType damageType) {
        return Bukkit.getUnsafe().createDamageSourceBuilder(damageType);
    }
    
    public interface Builder
    {
        @NotNull
        Builder withCausingEntity(@NotNull final Entity p0);
        
        @NotNull
        Builder withDirectEntity(@NotNull final Entity p0);
        
        @NotNull
        Builder withDamageLocation(@NotNull final Location p0);
        
        @NotNull
        DamageSource build();
    }
}
