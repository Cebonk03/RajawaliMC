/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.kinds;

import com.mojang.datafixers.util.Function3;
import java.util.function.Function;

final class Applicative$$Lambda
implements Function {
    private static transient /* synthetic */ String TabeQMSRgS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Applicative$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Function3)object).curry();
    }
}

