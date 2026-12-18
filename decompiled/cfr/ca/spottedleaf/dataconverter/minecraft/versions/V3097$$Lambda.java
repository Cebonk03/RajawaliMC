/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Set;
import java.util.function.Predicate;

final class V3097$$Lambda
implements Predicate {
    private final Set arg$1;
    private static transient /* synthetic */ String idKRESiGKY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3097$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public boolean test(Object object) {
        return this.arg$1.contains((String)object);
    }
}

