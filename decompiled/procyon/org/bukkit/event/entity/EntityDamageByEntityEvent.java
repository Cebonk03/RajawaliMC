// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Function;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;

public class EntityDamageByEntityEvent extends EntityDamageEvent
{
    private final Entity damager;
    private final boolean critical;
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageByEntityEvent(@NotNull final Entity damager, @NotNull final Entity damagee, @NotNull final DamageCause cause, final double damage) {
        this(damager, damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), damage);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageByEntityEvent(@NotNull final Entity damager, @NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final DamageSource damageSource, final double damage) {
        super(damagee, cause, damageSource, damage);
        this.damager = damager;
        this.critical = false;
    }
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageByEntityEvent(@NotNull final Entity damager, @NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final Map<DamageModifier, Double> modifiers, @NotNull final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        this(damager, damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), modifiers, modifierFunctions);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageByEntityEvent(@NotNull final Entity damager, @NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final DamageSource damageSource, @NotNull final Map<DamageModifier, Double> modifiers, @NotNull final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        super(damagee, cause, damageSource, modifiers, modifierFunctions);
        this.damager = damager;
        this.critical = false;
    }
    
    @ApiStatus.Internal
    public EntityDamageByEntityEvent(@NotNull final Entity damager, @NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final DamageSource damageSource, @NotNull final Map<DamageModifier, Double> modifiers, @NotNull final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions, final boolean critical) {
        super(damagee, cause, damageSource, modifiers, modifierFunctions);
        this.damager = damager;
        this.critical = critical;
    }
    
    @NotNull
    public Entity getDamager() {
        return this.damager;
    }
    
    public boolean isCritical() {
        return this.critical;
    }
    
    @NotNull
    @Override
    public DamageSource getDamageSource() {
        return super.getDamageSource();
    }
}
