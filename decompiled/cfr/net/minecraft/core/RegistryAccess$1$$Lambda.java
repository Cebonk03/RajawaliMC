/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;

final class RegistryAccess$1$$Lambda
implements Function {
    private static transient /* synthetic */ String KgKcUUDDqJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryAccess$1$$Lambda() {
    }

    public Object apply(Object object) {
        return RegistryAccess.RegistryEntry.fromMapEntry((Map.Entry)object);
    }
}

