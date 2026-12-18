/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.core.impl;

import java.util.List;
import java.util.function.Consumer;
import org.apache.logging.log4j.core.util.ContextDataProvider;

final class ThreadContextDataInjector$$Lambda
implements Consumer {
    private final List arg$1;
    private static transient /* synthetic */ String KeDesrItIz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ThreadContextDataInjector$$Lambda(List list) {
        this.arg$1 = list;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((ContextDataProvider)object);
    }
}

