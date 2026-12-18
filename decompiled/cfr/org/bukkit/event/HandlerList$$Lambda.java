/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event;

import java.util.Set;
import java.util.function.Consumer;

final class HandlerList$$Lambda
implements Consumer {
    private final Set arg$1;
    private static transient /* synthetic */ String EZyNlbivmy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HandlerList$$Lambda(Set set) {
        this.arg$1 = set;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((String)object);
    }
}

