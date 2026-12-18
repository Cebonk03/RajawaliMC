/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.families;

import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import java.util.function.Supplier;

final class RecursiveTypeFamily$$Lambda
implements Supplier {
    private final RecursiveTypeFamily arg$1;
    private final int arg$2;
    private static transient /* synthetic */ String dFKXdWHVYQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecursiveTypeFamily$$Lambda(RecursiveTypeFamily recursiveTypeFamily, int n) {
        this.arg$1 = recursiveTypeFamily;
        this.arg$2 = n;
    }

    public Object get() {
        return this.arg$1.lambda$apply$1(this.arg$2);
    }
}

