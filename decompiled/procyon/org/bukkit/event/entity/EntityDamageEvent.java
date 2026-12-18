// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Functions;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.EnumMap;
import com.google.common.collect.ImmutableMap;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.damage.DamageType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.damage.DamageSource;
import java.util.Map;
import com.google.common.base.Function;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityDamageEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private static final DamageModifier[] MODIFIERS;
    private static final Function<? super Double, Double> ZERO;
    private final Map<DamageModifier, Double> modifiers;
    private final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions;
    private final Map<DamageModifier, Double> originals;
    private final DamageCause cause;
    private final DamageSource damageSource;
    private boolean cancelled;
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull final Entity damagee, @NotNull final DamageCause cause, final double damage) {
        this(damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), damage);
    }
    
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final DamageSource damageSource, final double damage) {
        this(damagee, cause, damageSource, new EnumMap<DamageModifier, Double>(ImmutableMap.of(DamageModifier.BASE, Double.valueOf(damage))), new EnumMap<DamageModifier, Function<? super Double, Double>>(ImmutableMap.of(DamageModifier.BASE, EntityDamageEvent.ZERO)));
    }
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final Map<DamageModifier, Double> modifiers, @NotNull final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        this(damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), modifiers, modifierFunctions);
    }
    
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull final Entity damagee, @NotNull final DamageCause cause, @NotNull final DamageSource damageSource, @NotNull final Map<DamageModifier, Double> modifiers, @NotNull final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        super(damagee);
        Preconditions.checkArgument(modifiers.containsKey(DamageModifier.BASE), (Object)"BASE DamageModifier missing");
        Preconditions.checkArgument(!modifiers.containsKey(null), (Object)"Cannot have null DamageModifier");
        for (final Double value : modifiers.values()) {
            Preconditions.checkArgument(value != null, (Object)"Cannot have null modifier values");
        }
        Preconditions.checkArgument(modifiers.keySet().equals(modifierFunctions.keySet()), (Object)"Must have a modifier function for each DamageModifier");
        for (final Function<? super Double, Double> function : modifierFunctions.values()) {
            Preconditions.checkArgument(function != null, (Object)"Cannot have null modifier function");
        }
        this.originals = new EnumMap<DamageModifier, Double>(modifiers);
        this.cause = cause;
        this.modifiers = modifiers;
        this.modifierFunctions = modifierFunctions;
        this.damageSource = damageSource;
    }
    
    public double getOriginalDamage(@NotNull final DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, (Object)"Cannot have null DamageModifier");
        final Double damage = this.originals.get(type);
        return (damage != null) ? damage : 0.0;
    }
    
    public void setDamage(@NotNull final DamageModifier type, final double damage) throws IllegalArgumentException, UnsupportedOperationException {
        Preconditions.checkArgument(type != null, (Object)"Cannot have null DamageModifier");
        if (!this.modifiers.containsKey(type)) {
            throw new UnsupportedOperationException(String.valueOf(type) + " is not applicable to " + String.valueOf(this.getEntity()));
        }
        this.modifiers.put(type, damage);
    }
    
    public double getDamage(@NotNull final DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, (Object)"Cannot have null DamageModifier");
        final Double damage = this.modifiers.get(type);
        return (damage == null) ? 0.0 : damage;
    }
    
    public boolean isApplicable(@NotNull final DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, (Object)"Cannot have null DamageModifier");
        return this.modifiers.containsKey(type);
    }
    
    public double getDamage() {
        return this.getDamage(DamageModifier.BASE);
    }
    
    public final double getFinalDamage() {
        double damage = 0.0;
        for (final DamageModifier modifier : EntityDamageEvent.MODIFIERS) {
            damage += this.getDamage(modifier);
        }
        return damage;
    }
    
    public void setDamage(final double damage) {
        double remaining = damage;
        double oldRemaining = this.getDamage(DamageModifier.BASE);
        for (final DamageModifier modifier : EntityDamageEvent.MODIFIERS) {
            if (this.isApplicable(modifier)) {
                final Function<? super Double, Double> modifierFunction = (Function<? super Double, Double>)this.modifierFunctions.get(modifier);
                final double newVanilla = modifierFunction.apply(remaining);
                final double oldVanilla = modifierFunction.apply(oldRemaining);
                final double difference = oldVanilla - newVanilla;
                final double old = this.getDamage(modifier);
                if (old > 0.0) {
                    this.setDamage(modifier, Math.max(0.0, old - difference));
                }
                else {
                    this.setDamage(modifier, Math.min(0.0, old - difference));
                }
                remaining += newVanilla;
                oldRemaining += oldVanilla;
            }
        }
        this.setDamage(DamageModifier.BASE, damage);
    }
    
    @NotNull
    public DamageCause getCause() {
        return this.cause;
    }
    
    @NotNull
    public DamageSource getDamageSource() {
        return this.damageSource;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityDamageEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityDamageEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
        MODIFIERS = DamageModifier.values();
        ZERO = Functions.constant((Object)-0.0);
    }
    
    @Deprecated(since = "1.12")
    public enum DamageModifier
    {
        BASE, 
        INVULNERABILITY_REDUCTION, 
        FREEZING, 
        HARD_HAT, 
        BLOCKING, 
        ARMOR, 
        RESISTANCE, 
        MAGIC, 
        ABSORPTION;
    }
    
    public enum DamageCause
    {
        KILL, 
        WORLD_BORDER, 
        CONTACT, 
        ENTITY_ATTACK, 
        ENTITY_SWEEP_ATTACK, 
        PROJECTILE, 
        SUFFOCATION, 
        FALL, 
        FIRE, 
        FIRE_TICK, 
        MELTING, 
        LAVA, 
        DROWNING, 
        BLOCK_EXPLOSION, 
        ENTITY_EXPLOSION, 
        VOID, 
        LIGHTNING, 
        SUICIDE, 
        STARVATION, 
        POISON, 
        MAGIC, 
        WITHER, 
        FALLING_BLOCK, 
        THORNS, 
        @Deprecated
        DRAGON_BREATH, 
        FLY_INTO_WALL, 
        HOT_FLOOR, 
        CAMPFIRE, 
        CRAMMING, 
        DRYOUT, 
        FREEZE, 
        SONIC_BOOM, 
        CUSTOM;
    }
}
