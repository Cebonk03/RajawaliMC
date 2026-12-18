/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;

final class GlobalPos$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String wiceyOLgQd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GlobalPos$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return GlobalPos.of((ResourceKey)object, (BlockPos)object2);
    }
}

