// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.world.damagesource;

import io.papermc.paper.InternalAPIBridge;
import org.bukkit.entity.LivingEntity;
import org.bukkit.damage.DamageSource;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CombatEntry
{
    DamageSource getDamageSource();
    
    float getDamage();
    
    FallLocationType getFallLocationType();
    
    float getFallDistance();
    
    default CombatEntry combatEntry(final LivingEntity entity, final DamageSource damageSource, final float damage) {
        return InternalAPIBridge.get().createCombatEntry(entity, damageSource, damage);
    }
    
    default CombatEntry combatEntry(final DamageSource damageSource, final float damage, final FallLocationType fallLocationType, final float fallDistance) {
        return InternalAPIBridge.get().createCombatEntry(damageSource, damage, fallLocationType, fallDistance);
    }
}
