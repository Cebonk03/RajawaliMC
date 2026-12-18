/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.mapping;

import io.papermc.paper.configuration.mapping.FieldProcessor;
import io.papermc.paper.configuration.mapping.MergeMap;
import java.lang.reflect.AnnotatedType;
import java.util.Map;

final class MergeMap$Factory$$Lambda
implements FieldProcessor {
    private final MergeMap arg$1;
    private static transient /* synthetic */ String EgCkhdpNEw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MergeMap$Factory$$Lambda(MergeMap mergeMap) {
        this.arg$1 = mergeMap;
    }

    public Object process(AnnotatedType annotatedType, Object object, Object object2) {
        return MergeMap.Factory.lambda$make$0(this.arg$1, annotatedType, (Map)object, (Map)object2);
    }
}

