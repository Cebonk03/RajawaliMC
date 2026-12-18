/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.util;

import java.util.function.Function;
import net.kyori.adventure.util.InheritanceAwareMapImpl;

final class InheritanceAwareMapImpl$$Lambda
implements Function {
    private final InheritanceAwareMapImpl arg$1;
    private static transient /* synthetic */ String hdCEkVMCao = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InheritanceAwareMapImpl$$Lambda(InheritanceAwareMapImpl inheritanceAwareMapImpl) {
        this.arg$1 = inheritanceAwareMapImpl;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$get$0((Class)object);
    }
}

