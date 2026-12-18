/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.WrittenBookPredicate;

final class WrittenBookPredicate$PagePredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String NXlgfZDEwi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WrittenBookPredicate$PagePredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((WrittenBookPredicate.PagePredicate)object).contents();
    }
}

