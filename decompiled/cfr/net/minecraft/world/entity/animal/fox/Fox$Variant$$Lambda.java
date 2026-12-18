/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.fox;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.fox.Fox;

final class Fox$Variant$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String VWvsazxWxn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Fox$Variant$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Fox.Variant)object).getId();
    }
}

