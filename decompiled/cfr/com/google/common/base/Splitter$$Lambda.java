/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.base;

import com.google.common.base.CharMatcher;
import com.google.common.base.Splitter;
import java.util.Iterator;

final class Splitter$$Lambda
implements Splitter.Strategy {
    private final CharMatcher arg$1;
    private static transient /* synthetic */ String eIjaiDiJqu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Splitter$$Lambda(CharMatcher charMatcher) {
        this.arg$1 = charMatcher;
    }

    public Iterator iterator(Splitter splitter, CharSequence charSequence) {
        return Splitter.lambda$on$0(this.arg$1, splitter, charSequence);
    }
}

