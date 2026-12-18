/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.math;

import com.mojang.math.SymmetricGroup3;
import java.util.function.Predicate;

final class SymmetricGroup3$$Lambda
implements Predicate {
    private final SymmetricGroup3 arg$1;
    private static transient /* synthetic */ String EhavBkCdfE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SymmetricGroup3$$Lambda(SymmetricGroup3 symmetricGroup3) {
        this.arg$1 = symmetricGroup3;
    }

    public boolean test(Object object) {
        return SymmetricGroup3.lambda$static$2(this.arg$1, (SymmetricGroup3)((Object)object));
    }
}

