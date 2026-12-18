/*
 * Decompiled with CFR 0.152.
 */
package org.jline.keymap;

import java.util.Deque;
import java.util.function.IntConsumer;

final class BindingReader$$Lambda
implements IntConsumer {
    private final Deque arg$1;
    private static transient /* synthetic */ String OuHuTWEHAn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BindingReader$$Lambda(Deque deque) {
        this.arg$1 = deque;
    }

    @Override
    public void accept(int n) {
        this.arg$1.addLast(n);
    }
}

