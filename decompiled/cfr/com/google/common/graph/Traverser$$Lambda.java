/*
 * Decompiled with CFR 0.152.
 */
package com.google.common.graph;

import com.google.common.collect.ImmutableSet;
import com.google.common.graph.Traverser;
import java.util.Iterator;

final class Traverser$$Lambda
implements Iterable {
    private final Traverser arg$1;
    private final ImmutableSet arg$2;
    private static transient /* synthetic */ String SibasDHNdg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Traverser$$Lambda(Traverser traverser, ImmutableSet immutableSet) {
        this.arg$1 = traverser;
        this.arg$2 = immutableSet;
    }

    public Iterator iterator() {
        return this.arg$1.lambda$breadthFirst$0(this.arg$2);
    }
}

