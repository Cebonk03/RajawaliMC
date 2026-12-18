/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import io.papermc.paper.util.MCUtil;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.potion.PotionEffect;

public final class PaperApplyStatusEffects
extends Record
implements ConsumeEffect.ApplyStatusEffects,
PaperConsumableEffect {
    private final ApplyStatusEffectsConsumeEffect internal;
    private static transient /* synthetic */ String CUyVfPaWlT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperApplyStatusEffects(ApplyStatusEffectsConsumeEffect internal) {
        this.internal = internal;
    }

    @Override
    public List<PotionEffect> effects() {
        return MCUtil.transformUnmodifiable(this.internal().effects(), CraftPotionUtil::toBukkit);
    }

    @Override
    public float probability() {
        return this.internal.probability();
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{PaperApplyStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{PaperApplyStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{PaperApplyStatusEffects.class, "internal", "internal"}, this, o);
    }

    @Override
    public ApplyStatusEffectsConsumeEffect internal() {
        return this.internal;
    }
}

