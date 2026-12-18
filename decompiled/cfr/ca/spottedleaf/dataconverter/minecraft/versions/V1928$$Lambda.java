/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.function.Function;

final class V1928$$Lambda
implements Function {
    private final HashMap arg$1;
    private static transient /* synthetic */ String KZLBynzRew = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V1928$$Lambda(HashMap hashMap) {
        this.arg$1 = hashMap;
    }

    public Object apply(Object object) {
        return this.arg$1.get((String)object);
    }
}

