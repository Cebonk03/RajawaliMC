/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.util.Ease;
import net.minecraft.util.EasingType;

final class EasingType$$Lambda
implements EasingType {
    private static transient /* synthetic */ String JNQNCRvwVm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EasingType$$Lambda() {
    }

    @Override
    public float apply(float f) {
        return Ease.outSine(f);
    }
}

