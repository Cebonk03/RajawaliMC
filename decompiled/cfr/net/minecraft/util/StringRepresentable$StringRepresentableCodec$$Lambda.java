/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

final class StringRepresentable$StringRepresentableCodec$$Lambda
implements IntFunction {
    private final StringRepresentable[] arg$1;
    private static transient /* synthetic */ String DkSJsFFfSj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StringRepresentable$StringRepresentableCodec$$Lambda(StringRepresentable[] stringRepresentableArray) {
        this.arg$1 = stringRepresentableArray;
    }

    public Object apply(int n) {
        return StringRepresentable.StringRepresentableCodec.lambda$new$0(this.arg$1, n);
    }
}

