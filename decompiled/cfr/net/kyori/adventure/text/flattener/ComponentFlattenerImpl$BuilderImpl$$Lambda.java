/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.flattener;

import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattenerImpl;
import net.kyori.adventure.text.flattener.FlattenerListener;

final class ComponentFlattenerImpl$BuilderImpl$$Lambda
implements Consumer {
    private final ComponentFlattenerImpl arg$1;
    private final FlattenerListener arg$2;
    private final int arg$3;
    private final int arg$4;
    private static transient /* synthetic */ String BPFSoADZwz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ComponentFlattenerImpl$BuilderImpl$$Lambda(ComponentFlattenerImpl componentFlattenerImpl, FlattenerListener flattenerListener, int n, int n2) {
        this.arg$1 = componentFlattenerImpl;
        this.arg$2 = flattenerListener;
        this.arg$3 = n;
        this.arg$4 = n2;
    }

    public void accept(Object object) {
        ComponentFlattenerImpl.BuilderImpl.lambda$complexMapper$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (Component)object);
    }
}

