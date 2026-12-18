/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import com.google.common.base.Function;
import com.google.common.base.Functions;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityDamageEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private static final DamageModifier[] MODIFIERS = DamageModifier.values();
    private static final Function<? super Double, Double> ZERO = Functions.constant(-0.0);
    private final Map<DamageModifier, Double> modifiers;
    private final Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions;
    private final Map<DamageModifier, Double> originals;
    private final DamageCause cause;
    private final DamageSource damageSource;
    private boolean cancelled;
    private static transient /* synthetic */ String IBduYWWoLy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.20.4", forRemoval=true)
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull Entity damagee, @NotNull DamageCause cause, double damage) {
        this(damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), damage);
    }

    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull Entity damagee, @NotNull DamageCause cause, @NotNull DamageSource damageSource, double damage) {
        this(damagee, cause, damageSource, new EnumMap<DamageModifier, Double>(ImmutableMap.of(DamageModifier.BASE, damage)), new EnumMap<DamageModifier, Function<? super Double, Double>>(ImmutableMap.of(DamageModifier.BASE, ZERO)));
    }

    @Deprecated(since="1.20.4", forRemoval=true)
    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull Entity damagee, @NotNull DamageCause cause, @NotNull Map<DamageModifier, Double> modifiers, @NotNull Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        this(damagee, cause, DamageSource.builder(DamageType.GENERIC).build(), modifiers, modifierFunctions);
    }

    @ApiStatus.Internal
    public EntityDamageEvent(@NotNull Entity damagee, @NotNull DamageCause cause, @NotNull DamageSource damageSource, @NotNull Map<DamageModifier, Double> modifiers, @NotNull Map<DamageModifier, ? extends Function<? super Double, Double>> modifierFunctions) {
        super(damagee);
        Preconditions.checkArgument(modifiers.containsKey((Object)DamageModifier.BASE), "BASE DamageModifier missing");
        Preconditions.checkArgument(!modifiers.containsKey(null), "Cannot have null DamageModifier");
        for (Double d : modifiers.values()) {
            Preconditions.checkArgument(d != null, "Cannot have null modifier values");
        }
        Preconditions.checkArgument(modifiers.keySet().equals(modifierFunctions.keySet()), "Must have a modifier function for each DamageModifier");
        for (Function function : modifierFunctions.values()) {
            Preconditions.checkArgument(function != null, "Cannot have null modifier function");
        }
        this.originals = new EnumMap<DamageModifier, Double>(modifiers);
        this.cause = cause;
        this.modifiers = modifiers;
        this.modifierFunctions = modifierFunctions;
        this.damageSource = damageSource;
    }

    public double getOriginalDamage(@NotNull DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, "Cannot have null DamageModifier");
        Double damage = this.originals.get((Object)type);
        return damage != null ? damage : 0.0;
    }

    public void setDamage(@NotNull DamageModifier type, double damage) throws IllegalArgumentException, UnsupportedOperationException {
        Preconditions.checkArgument(type != null, "Cannot have null DamageModifier");
        if (!this.modifiers.containsKey((Object)type)) {
            throw new UnsupportedOperationException(String.valueOf((Object)type) + " is not applicable to " + String.valueOf(this.getEntity()));
        }
        this.modifiers.put(type, damage);
    }

    public double getDamage(@NotNull DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, "Cannot have null DamageModifier");
        Double damage = this.modifiers.get((Object)type);
        return damage == null ? 0.0 : damage;
    }

    public boolean isApplicable(@NotNull DamageModifier type) throws IllegalArgumentException {
        Preconditions.checkArgument(type != null, "Cannot have null DamageModifier");
        return this.modifiers.containsKey((Object)type);
    }

    public double getDamage() {
        return this.getDamage(DamageModifier.BASE);
    }

    public final double getFinalDamage() {
        double damage = 0.0;
        for (DamageModifier modifier : MODIFIERS) {
            damage += this.getDamage(modifier);
        }
        return damage;
    }

    public void setDamage(double damage) {
        double remaining = damage;
        double oldRemaining = this.getDamage(DamageModifier.BASE);
        for (DamageModifier modifier : MODIFIERS) {
            if (!this.isApplicable(modifier)) continue;
            Function<? super Double, Double> modifierFunction = this.modifierFunctions.get((Object)modifier);
            double newVanilla = modifierFunction.apply((Double)remaining);
            double oldVanilla = modifierFunction.apply((Double)oldRemaining);
            double difference = oldVanilla - newVanilla;
            double old = this.getDamage(modifier);
            if (old > 0.0) {
                this.setDamage(modifier, Math.max(0.0, old - difference));
            } else {
                this.setDamage(modifier, Math.min(0.0, old - difference));
            }
            remaining += newVanilla;
            oldRemaining += oldVanilla;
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
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public static enum DamageCause {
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

    @Deprecated(since="1.12")
    public static enum DamageModifier {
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
}

