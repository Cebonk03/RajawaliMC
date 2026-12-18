/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import com.mojang.util.UndashedUuid;
import java.util.UUID;
import java.util.function.Function;

final class UUIDUtil$$Lambda
implements Function {
    private static transient /* synthetic */ String jhCAJOLkrZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private UUIDUtil$$Lambda() {
    }

    public Object apply(Object object) {
        return UndashedUuid.toString((UUID)object);
    }
}

