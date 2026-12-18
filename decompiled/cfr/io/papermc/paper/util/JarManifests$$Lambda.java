/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import io.papermc.paper.util.JarManifests;
import java.util.function.Function;

final class JarManifests$$Lambda
implements Function {
    private final Class arg$1;
    private static transient /* synthetic */ String nJqqkTIvQe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private JarManifests$$Lambda(Class clazz) {
        this.arg$1 = clazz;
    }

    public Object apply(Object object) {
        return JarManifests.lambda$manifest$0(this.arg$1, (ClassLoader)object);
    }
}

