/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules.builder.matcher;

import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import java.lang.constant.MethodTypeDesc;
import java.util.function.Predicate;

final class MethodMatcher$Builder$MatchBuilder$$Lambda
implements Predicate {
    private final MethodTypeDesc arg$1;
    private static transient /* synthetic */ String jhXPyLFKQS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MethodMatcher$Builder$MatchBuilder$$Lambda(MethodTypeDesc methodTypeDesc) {
        this.arg$1 = methodTypeDesc;
    }

    public boolean test(Object object) {
        return MethodMatcher.Builder.MatchBuilder.lambda$desc$1(this.arg$1, (String)object);
    }
}

