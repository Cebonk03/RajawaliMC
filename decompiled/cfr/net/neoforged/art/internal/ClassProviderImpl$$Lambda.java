/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.function.Function;
import net.neoforged.art.internal.ClassProviderImpl;

final class ClassProviderImpl$$Lambda
implements Function {
    private final ClassProviderImpl arg$1;
    private static transient /* synthetic */ String sdCNMFubEz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClassProviderImpl$$Lambda(ClassProviderImpl classProviderImpl) {
        this.arg$1 = classProviderImpl;
    }

    public Object apply(Object object) {
        return this.arg$1.computeClassInfo((String)object);
    }
}

