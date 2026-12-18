/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.component.TypedDataComponent;

final class DataComponentExactPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String gCKicVKbFx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentExactPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return TypedDataComponent.fromEntryUnchecked((Map.Entry)object);
    }
}

