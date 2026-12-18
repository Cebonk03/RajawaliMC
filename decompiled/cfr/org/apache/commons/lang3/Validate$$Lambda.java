/*
 * Decompiled with CFR 0.152.
 */
package org.apache.commons.lang3;

import java.util.function.Supplier;
import org.apache.commons.lang3.Validate;

final class Validate$$Lambda
implements Supplier {
    private final String arg$1;
    private final Object[] arg$2;
    private static transient /* synthetic */ String WdDnZsBjeg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Validate$$Lambda(String string, Object[] objectArray) {
        this.arg$1 = string;
        this.arg$2 = objectArray;
    }

    public Object get() {
        return Validate.lambda$toSupplier$1(this.arg$1, this.arg$2);
    }
}

