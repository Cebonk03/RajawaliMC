/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;

final class LayeredRegistryAccess$$Lambda
implements Consumer {
    private final Map arg$1;
    private static transient /* synthetic */ String HDToQMdDTk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LayeredRegistryAccess$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object) {
        LayeredRegistryAccess.lambda$collectRegistries$1(this.arg$1, (RegistryAccess.RegistryEntry)object);
    }
}

