/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.scores;

import java.util.function.ToIntFunction;
import net.minecraft.world.scores.DisplaySlot;

final class DisplaySlot$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String fHeOEzvyJD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DisplaySlot$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((DisplaySlot)object).id();
    }
}

