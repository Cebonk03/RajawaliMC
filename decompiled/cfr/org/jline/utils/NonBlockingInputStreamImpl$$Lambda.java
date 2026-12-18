/*
 * Decompiled with CFR 0.152.
 */
package org.jline.utils;

import org.jline.utils.NonBlockingInputStreamImpl;

final class NonBlockingInputStreamImpl$$Lambda
implements Runnable {
    private final NonBlockingInputStreamImpl arg$1;
    private static transient /* synthetic */ String SUQltCOKmu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NonBlockingInputStreamImpl$$Lambda(NonBlockingInputStreamImpl nonBlockingInputStreamImpl) {
        this.arg$1 = nonBlockingInputStreamImpl;
    }

    @Override
    public void run() {
        this.arg$1.run();
    }
}

