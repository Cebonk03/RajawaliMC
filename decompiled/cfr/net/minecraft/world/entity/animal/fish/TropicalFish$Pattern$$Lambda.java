/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.fish;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.fish.TropicalFish;

final class TropicalFish$Pattern$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String TzWFmJNpRx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TropicalFish$Pattern$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((TropicalFish.Pattern)object).getPackedId();
    }
}

