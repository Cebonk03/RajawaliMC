/*
 * Decompiled with CFR 0.152.
 */
package org.apache.commons.lang3.function;

import java.util.function.Supplier;

public class Suppliers {
    private static Supplier NUL = () -> null;
    private static transient /* synthetic */ String DcvHOFNvsj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T> T get(Supplier<T> supplier) {
        return supplier == null ? null : (T)supplier.get();
    }

    public static <T> Supplier<T> nul() {
        return NUL;
    }

    @Deprecated
    public Suppliers() {
    }
}

