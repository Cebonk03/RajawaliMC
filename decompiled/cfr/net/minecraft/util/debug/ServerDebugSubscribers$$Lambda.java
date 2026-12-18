/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debug;

import java.util.List;
import java.util.function.Predicate;

final class ServerDebugSubscribers$$Lambda
implements Predicate {
    private static transient /* synthetic */ String IaKNVCCNgn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerDebugSubscribers$$Lambda() {
    }

    public boolean test(Object object) {
        return ((List)object).isEmpty();
    }
}

