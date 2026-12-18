/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.WritableBookPredicate;

final class WritableBookPredicate$PagePredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String ltAHItcZDg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WritableBookPredicate$PagePredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((WritableBookPredicate.PagePredicate)object).contents();
    }
}

