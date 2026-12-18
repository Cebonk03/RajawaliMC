/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.entrypoint.classloader.group;

import io.papermc.paper.plugin.entrypoint.classloader.group.LockingClassLoaderGroup;
import java.util.function.Function;

final class LockingClassLoaderGroup$$Lambda
implements Function {
    private static transient /* synthetic */ String mhsgzjEwGq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LockingClassLoaderGroup$$Lambda() {
    }

    public Object apply(Object object) {
        return LockingClassLoaderGroup.lambda$getClassByName$0((String)object);
    }
}

