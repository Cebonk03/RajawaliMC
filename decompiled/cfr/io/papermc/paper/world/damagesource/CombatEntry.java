/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.world.damagesource;

import io.papermc.paper.InternalAPIBridge;
import io.papermc.paper.world.damagesource.FallLocationType;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CombatEntry {
    public DamageSource getDamageSource();

    public float getDamage();

    public @Nullable FallLocationType getFallLocationType();

    public float getFallDistance();

    public static CombatEntry combatEntry(LivingEntity entity, DamageSource damageSource, float damage) {
        return InternalAPIBridge.get().createCombatEntry(entity, damageSource, damage);
    }

    public static CombatEntry combatEntry(DamageSource damageSource, float damage, @Nullable FallLocationType fallLocationType, float fallDistance) {
        return InternalAPIBridge.get().createCombatEntry(damageSource, damage, fallLocationType, fallDistance);
    }
}

