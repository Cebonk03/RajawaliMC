/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;

public final class PaperClearAllStatusEffects
extends Record
implements ConsumeEffect.ClearAllStatusEffects,
PaperConsumableEffect {
    private final ClearAllStatusEffectsConsumeEffect internal;
    public static final ConsumeEffect.ClearAllStatusEffects INSTANCE = new PaperClearAllStatusEffects(ClearAllStatusEffectsConsumeEffect.INSTANCE);
    private static transient /* synthetic */ String npKzzvyiFg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperClearAllStatusEffects(ClearAllStatusEffectsConsumeEffect internal) {
        this.internal = internal;
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{PaperClearAllStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{PaperClearAllStatusEffects.class, "internal", "internal"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{PaperClearAllStatusEffects.class, "internal", "internal"}, this, o);
    }

    @Override
    public ClearAllStatusEffectsConsumeEffect internal() {
        return this.internal;
    }
}

