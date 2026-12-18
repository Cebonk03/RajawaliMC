/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.impl;

import java.util.function.Supplier;
import org.apache.logging.log4j.core.impl.ContextDataInjectorFactory;

final class ContextDataInjectorFactory$$Lambda
implements Supplier {
    private static transient /* synthetic */ String PMUyrUVERy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ContextDataInjectorFactory$$Lambda() {
    }

    public Object get() {
        return ContextDataInjectorFactory.createDefaultInjector();
    }
}

