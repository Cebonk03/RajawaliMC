/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.templates.Sum;
import java.util.function.Supplier;

final class Sum$SumType$$Lambda
implements Supplier {
    private final Sum.SumType arg$1;
    private final String arg$2;
    private final int arg$3;
    private static transient /* synthetic */ String eCkouiSxWZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Sum$SumType$$Lambda(Sum.SumType sumType, String string, int n) {
        this.arg$1 = sumType;
        this.arg$2 = string;
        this.arg$3 = n;
    }

    public Object get() {
        return this.arg$1.lambda$findChoiceType$3(this.arg$2, this.arg$3);
    }
}

