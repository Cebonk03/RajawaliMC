/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.consumable;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.PaperConsumableEffect;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.kyori.adventure.key.Key;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;

public final class PaperPlaySound
extends Record
implements ConsumeEffect.PlaySound,
PaperConsumableEffect {
    private final PlaySoundConsumeEffect internal;
    private static transient /* synthetic */ String ZNSYOVrOTv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPlaySound(PlaySoundConsumeEffect internal) {
        this.internal = internal;
    }

    @Override
    public Key sound() {
        return PaperAdventure.asAdventure(this.internal.sound().value().location());
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{PaperPlaySound.class, "internal", "internal"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{PaperPlaySound.class, "internal", "internal"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{PaperPlaySound.class, "internal", "internal"}, this, o);
    }

    @Override
    public PlaySoundConsumeEffect internal() {
        return this.internal;
    }
}

