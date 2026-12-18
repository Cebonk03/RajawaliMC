/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules.builder.matcher;

import io.papermc.asm.rules.NameAndDescPredicate;
import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import java.util.function.Predicate;

public class MethodMatcherImpl
implements MethodMatcher {
    private final Predicate<String> byName;
    private final NameAndDescPredicate bytecodeNameAndDesc;
    private static transient /* synthetic */ String HhRnxJzKkF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    MethodMatcherImpl(Predicate<String> byName, NameAndDescPredicate bytecodeNameAndDesc) {
        this.byName = byName;
        this.bytecodeNameAndDesc = bytecodeNameAndDesc;
    }

    @Override
    public boolean matchesName(String name) {
        return this.byName.test(name);
    }

    @Override
    public boolean matches(String name, String descriptor) {
        return this.bytecodeNameAndDesc.test(name, descriptor);
    }
}

