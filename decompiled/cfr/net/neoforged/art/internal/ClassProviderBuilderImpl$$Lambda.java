/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.util.function.Function;
import net.neoforged.art.internal.ClassProviderBuilderImpl;

final class ClassProviderBuilderImpl$$Lambda
implements Function {
    private final byte[] arg$1;
    private static transient /* synthetic */ String pwPSNLLsSj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ClassProviderBuilderImpl$$Lambda(byte[] byArray) {
        this.arg$1 = byArray;
    }

    public Object apply(Object object) {
        return ClassProviderBuilderImpl.lambda$addClass$1(this.arg$1, (String)object);
    }
}

