/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl.synccontext.named;

import org.eclipse.aether.internal.impl.synccontext.named.NamedLockFactoryAdapterFactoryImpl;

final class NamedLockFactoryAdapterFactoryImpl$$Lambda
implements Runnable {
    private final NamedLockFactoryAdapterFactoryImpl arg$1;
    private static transient /* synthetic */ String VbnvEFOVLF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NamedLockFactoryAdapterFactoryImpl$$Lambda(NamedLockFactoryAdapterFactoryImpl namedLockFactoryAdapterFactoryImpl) {
        this.arg$1 = namedLockFactoryAdapterFactoryImpl;
    }

    @Override
    public void run() {
        this.arg$1.shutdown();
    }
}

