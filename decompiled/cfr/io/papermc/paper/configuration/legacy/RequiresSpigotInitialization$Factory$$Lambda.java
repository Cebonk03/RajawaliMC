/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.legacy;

import io.papermc.paper.configuration.legacy.RequiresSpigotInitialization;
import java.lang.reflect.AnnotatedElement;
import java.util.function.Function;

final class RequiresSpigotInitialization$Factory$$Lambda
implements Function {
    private final RequiresSpigotInitialization.Factory arg$1;
    private final AnnotatedElement arg$2;
    private static transient /* synthetic */ String XbNcaXHAkn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RequiresSpigotInitialization$Factory$$Lambda(RequiresSpigotInitialization.Factory factory, AnnotatedElement annotatedElement) {
        this.arg$1 = factory;
        this.arg$2 = annotatedElement;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$make$0(this.arg$2, (String)object);
    }
}

