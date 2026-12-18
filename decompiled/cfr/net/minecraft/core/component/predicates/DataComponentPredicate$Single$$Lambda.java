/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.DataComponentPredicate;

final class DataComponentPredicate$Single$$Lambda
implements Function {
    private final DataComponentPredicate.Type arg$1;
    private static transient /* synthetic */ String FgDZIosMCo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataComponentPredicate$Single$$Lambda(DataComponentPredicate.Type type) {
        this.arg$1 = type;
    }

    public Object apply(Object object) {
        return DataComponentPredicate.Single.lambda$wrapCodec$0(this.arg$1, (DataComponentPredicate)object);
    }
}

