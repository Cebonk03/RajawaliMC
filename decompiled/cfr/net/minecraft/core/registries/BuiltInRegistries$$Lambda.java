/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.registries;

import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

final class BuiltInRegistries$$Lambda
implements Consumer {
    private final Registry arg$1;
    private static transient /* synthetic */ String PiNIkXqTPQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BuiltInRegistries$$Lambda(Registry registry) {
        this.arg$1 = registry;
    }

    public void accept(Object object) {
        BuiltInRegistries.lambda$validate$51(this.arg$1, (Registry)object);
    }
}

