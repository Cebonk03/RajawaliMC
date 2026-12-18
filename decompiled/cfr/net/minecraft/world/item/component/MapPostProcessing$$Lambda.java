/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.function.ToIntFunction;
import net.minecraft.world.item.component.MapPostProcessing;

final class MapPostProcessing$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String tQjwqkRmQc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MapPostProcessing$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((MapPostProcessing)((Object)object)).id();
    }
}

