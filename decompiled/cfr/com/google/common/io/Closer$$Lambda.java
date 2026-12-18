/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.io;

import com.google.common.io.Closer;
import java.io.Closeable;

final class Closer$$Lambda
implements Closer.Suppressor {
    private static transient /* synthetic */ String mVUNYgcrMM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Closer$$Lambda() {
    }

    @Override
    public void suppress(Closeable closeable, Throwable throwable, Throwable throwable2) {
        Closer.lambda$static$0(closeable, throwable, throwable2);
    }
}

