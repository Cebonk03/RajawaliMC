/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.IntPredicate;
import net.minecraft.util.CubicSpline;

final class CubicSpline$Multipoint$$Lambda
implements IntPredicate {
    private final float arg$1;
    private final float[] arg$2;
    private static transient /* synthetic */ String uftJovLanQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CubicSpline$Multipoint$$Lambda(float f, float[] fArray) {
        this.arg$1 = f;
        this.arg$2 = fArray;
    }

    @Override
    public boolean test(int n) {
        return CubicSpline.Multipoint.lambda$findIntervalStart$0(this.arg$1, this.arg$2, n);
    }
}

