/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.ToIntFunction;
import net.minecraft.util.Keyframe;

final class KeyframeTrack$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String qrQbmRGdLw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KeyframeTrack$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Keyframe)object).ticks();
    }
}

