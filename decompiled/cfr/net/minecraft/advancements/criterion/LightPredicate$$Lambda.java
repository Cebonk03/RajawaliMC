/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.LightPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;

final class LightPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String JkaYeGARbz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LightPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return new LightPredicate((MinMaxBounds.Ints)object);
    }
}

