/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import java.util.Set;
import java.util.function.Predicate;

final class CraftServer$$Lambda
implements Predicate {
    private final Set arg$1;
    private static transient /* synthetic */ String naAgcRLkQu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftServer$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public boolean test(Object object) {
        return this.arg$1.contains((String)object);
    }
}

