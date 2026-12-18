/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.serializer;

import io.papermc.paper.configuration.serializer.StringRepresentableSerializer;
import java.util.function.Function;

final class StringRepresentableSerializer$$Lambda
implements Function {
    private final Class arg$1;
    private static transient /* synthetic */ String PwuifIllZr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StringRepresentableSerializer$$Lambda(Class clazz) {
        this.arg$1 = clazz;
    }

    public Object apply(Object object) {
        return StringRepresentableSerializer.lambda$createEntry$0(this.arg$1, (String)object);
    }
}

