/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.serialization;

import com.mojang.serialization.JavaOps;
import java.util.function.Supplier;

final class JavaOps$$Lambda
implements Supplier {
    private final Object arg$1;
    private static transient /* synthetic */ String HGeSvpBXmo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JavaOps$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object get() {
        return JavaOps.lambda$getList$15(this.arg$1);
    }
}

