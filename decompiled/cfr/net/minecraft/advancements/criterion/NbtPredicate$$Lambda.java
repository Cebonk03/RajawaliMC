/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.NbtPredicate;

final class NbtPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String eUWdHKjjgk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NbtPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((NbtPredicate)object).tag();
    }
}

