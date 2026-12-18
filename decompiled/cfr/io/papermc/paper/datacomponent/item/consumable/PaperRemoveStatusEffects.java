/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import org.bukkit.potion.PotionEffectType;

public final class PaperRemoveStatusEffects
extends Record
implements ConsumeEffect.RemoveStatusEffects,
PaperConsumableEffect {
    private final RemoveStatusEffectsConsumeEffect internal;
    private static transient /* synthetic */ String TlHDmhwSXF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperRemoveStatusEffects(RemoveStatusEffectsConsumeEffect internal) {
        this.internal = internal;
    }

    @Override
    public RegistryKeySet<PotionEffectType> removeEffects() {
        return PaperRegistrySets.convertToApi(RegistryKey.MOB_EFFECT, this.internal.effects());
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{PaperRemoveStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{PaperRemoveStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{PaperRemoveStatusEffects.class, "internal", "internal"}, this, o);
    }

    @Override
    public RemoveStatusEffectsConsumeEffect internal() {
        return this.internal;
    }
}

