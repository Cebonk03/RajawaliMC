/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

public final class PaperTeleportRandomly
extends Record
implements ConsumeEffect.TeleportRandomly,
PaperConsumableEffect {
    private final TeleportRandomlyConsumeEffect internal;
    private static transient /* synthetic */ String JQwktaLjgs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperTeleportRandomly(TeleportRandomlyConsumeEffect internal) {
        this.internal = internal;
    }

    @Override
    public float diameter() {
        return this.internal.diameter();
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{PaperTeleportRandomly.class, "internal", "internal"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{PaperTeleportRandomly.class, "internal", "internal"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{PaperTeleportRandomly.class, "internal", "internal"}, this, o);
    }

    @Override
    public TeleportRandomlyConsumeEffect internal() {
        return this.internal;
    }
}

