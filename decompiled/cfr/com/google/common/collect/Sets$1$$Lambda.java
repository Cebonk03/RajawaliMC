/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.collect;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.function.Predicate;

final class Sets$1$$Lambda
implements Predicate {
    private final Set arg$1;
    private static transient /* synthetic */ String gYNrVPeMMo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Sets$1$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public boolean test(Object object) {
        return Sets.1.lambda$stream$0(this.arg$1, object);
    }
}

