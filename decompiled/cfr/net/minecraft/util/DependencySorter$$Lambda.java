/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.google.common.collect.Multimap;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.util.DependencySorter;

final class DependencySorter$$Lambda
implements Consumer {
    private final DependencySorter arg$1;
    private final Multimap arg$2;
    private final Set arg$3;
    private final BiConsumer arg$4;
    private static transient /* synthetic */ String HzwUdRtFyy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DependencySorter$$Lambda(DependencySorter dependencySorter, Multimap multimap, Set set, BiConsumer biConsumer) {
        this.arg$1 = dependencySorter;
        this.arg$2 = multimap;
        this.arg$3 = set;
        this.arg$4 = biConsumer;
    }

    public void accept(Object object) {
        this.arg$1.lambda$visitDependenciesAndElement$0(this.arg$2, this.arg$3, this.arg$4, object);
    }
}

