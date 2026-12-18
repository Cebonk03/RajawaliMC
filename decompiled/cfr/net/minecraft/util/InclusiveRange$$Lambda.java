/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.function.Function;
import net.minecraft.util.InclusiveRange;

final class InclusiveRange$$Lambda
implements Function {
    private final Comparable arg$1;
    private final Comparable arg$2;
    private static transient /* synthetic */ String QKyuNukBnk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InclusiveRange$$Lambda(Comparable comparable, Comparable comparable2) {
        this.arg$1 = comparable;
        this.arg$2 = comparable2;
    }

    public Object apply(Object object) {
        return InclusiveRange.lambda$codec$2(this.arg$1, this.arg$2, (InclusiveRange)object);
    }
}

